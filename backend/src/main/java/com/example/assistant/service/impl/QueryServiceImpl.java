package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.dto.QueryDTO;
import com.example.assistant.dto.QueryResponse;
import com.example.assistant.dto.VectorSearchResult;
import com.example.assistant.entity.Chunk;
import com.example.assistant.mapper.ChunkMapper;
import com.example.assistant.mapper.UserMapper;
import com.example.assistant.service.AiService;
import com.example.assistant.service.EmbeddingService;
import com.example.assistant.service.QueryService;
import com.example.assistant.service.VectorService;
import com.example.assistant.util.SimilarityUtil;
import com.example.assistant.util.VectorUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class QueryServiceImpl implements QueryService {

    private static final List<Pattern> NOISE_PATTERNS = List.of(
            Pattern.compile("^[\\s　]*全体同学[：:].*$", Pattern.MULTILINE),
            Pattern.compile("为进一步提升[^，。；;!！?？\\n]*[，。；;!！?？]?"),
            Pattern.compile("以评促改[^，。；;!！?？\\n]*[，。；;!！?？]?"),
            Pattern.compile("以评促建[^，。；;!！?？\\n]*[，。；;!！?？]?"),
            Pattern.compile("推动学校持续[^，。；;!！?？\\n]*[，。；;!！?？]?"));

    private final ChunkMapper chunkMapper;
    private final UserMapper userMapper;
    private final AiService aiService;
    private final EmbeddingService embeddingService;
    private final VectorService vectorService;

    public QueryServiceImpl(ChunkMapper chunkMapper, UserMapper userMapper, AiService aiService,
            EmbeddingService embeddingService, VectorService vectorService) {
        this.chunkMapper = chunkMapper;
        this.userMapper = userMapper;
        this.aiService = aiService;
        this.embeddingService = embeddingService;
        this.vectorService = vectorService;
    }

    @Override
    public QueryResponse query(Long userId, QueryDTO dto) {
        QueryContext queryContext = buildQueryContext(userId, dto);
        if (queryContext.empty()) {
            return new QueryResponse("当前知识库中没有找到相关内容，请先上传学习资料。", List.of());
        }
        String answer = aiService.chat(queryContext.systemPrompt(), queryContext.userPrompt());
        return new QueryResponse(answer, queryContext.references());
    }

    @Override
    public SseEmitter queryStream(Long userId, QueryDTO dto) {
        SseEmitter emitter = new SseEmitter(60_000L);
        CompletableFuture.runAsync(() -> {
            try {
                QueryContext queryContext = buildQueryContext(userId, dto);
                if (queryContext.empty()) {
                    sendEvent(emitter, "message", "当前知识库中没有找到相关内容，请先上传学习资料。");
                    sendEvent(emitter, "references", List.of());
                    emitter.complete();
                    return;
                }
                // #region debug-point query-stream-context
                reportDebug(Map.of(
                        "stage", "query-context-built",
                        "question", preview(dto.getQuestion(), 120),
                        "references", queryContext.references(),
                        "systemPromptPreview", preview(queryContext.systemPrompt(), 260),
                        "userPromptPreview", preview(queryContext.userPrompt(), 500)));
                // #endregion
                sendEvent(emitter, "references", queryContext.references());
                aiService.chatStream(queryContext.systemPrompt(), queryContext.userPrompt(),
                        chunk -> sendEvent(emitter, "message", chunk));
                emitter.complete();
            } catch (Exception e) {
                sendEvent(emitter, "error", e.getMessage() == null ? "流式问答失败" : e.getMessage());
                emitter.complete();
            }
        });
        return emitter;
    }

    private QueryContext buildQueryContext(Long userId, QueryDTO dto) {
        if (userMapper.findById(userId) == null) {
            throw new BusinessException(404, "用户不存在");
        }

        float[] questionEmbedding = embeddingService.embed(dto.getQuestion());
        List<ChunkScore> scores = searchByVectorService(userId, questionEmbedding);
        if (scores.isEmpty()) {
            scores = searchByLocalHybrid(userId, dto.getQuestion(), questionEmbedding);
        }

        if (scores.isEmpty() || scores.get(0).score() <= 0) {
            return new QueryContext("", "", List.of(), true);
        }

        List<String> references = scores.stream()
                .filter(item -> item.score() > 0)
                .limit(3)
                .map(item -> compactText(stripNoiseLines(item.chunk().getContent()), 180))
                .filter(item -> !item.isBlank())
                .toList();

        String context = scores.stream()
                .filter(item -> item.score() > 0)
                .limit(3)
                .map(item -> preserveText(stripNoiseLines(item.chunk().getContent()), 360))
                .filter(item -> !item.isBlank())
                .map(item -> "【片段】\n" + item)
                .collect(Collectors.joining("\n\n"));
        String systemPrompt = "你是一个没有感情的、极度精准的文档信息提取器。你只能基于给定资料片段回答，不允许补充片段中没有明确提及的信息。\n\n"
                + "必须严格遵守以下规则：\n"
                + "1. 严禁输出任何通知头、称呼、问候语、客套话、宣传口号、总结性空话、落款、鼓励性建议。\n"
                + "2. 如果用户问的是时间、地点、对象、方式、流程、要求、材料、步骤，回答第一行必须直接给出核心事实，并使用 Markdown 粗体，例如：**开展时间：4月22日至25日**。\n"
                + "3. 只保留与问题直接相关的事实，不要复述整段原文，不要照抄无关句子。\n"
                + "4. 输出必须使用标准 Markdown。每一个关键要点、每一个数字序号条目之间，必须使用双换行符分隔。\n"
                + "5. 如果需要列步骤，必须使用 1. 2. 3. 这种有序列表，并且每一项之间保留双换行。\n"
                + "6. 如果资料中找不到确切答案，直接回答：当前资料未提及该细节。不要猜测，不要脑补，不要给模糊建议。\n"
                + "7. 禁止出现“全体同学”“为了进一步提升”“建议先理解上面的结论”等噪音措辞，除非用户明确询问这些原句本身。";
        String userPrompt = "【用户问题】\n" + dto.getQuestion()
                + "\n\n【FAISS 检索切片片段】\n" + context
                + "\n\n请只提取与问题直接相关的关键信息，并按规则输出。";
        return new QueryContext(systemPrompt, userPrompt, references, false);
    }

    private void sendEvent(SseEmitter emitter, String name, Object data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data));
        } catch (IOException e) {
            throw new BusinessException(500, "发送流式响应失败：" + e.getMessage());
        }
    }

    private List<ChunkScore> searchByVectorService(Long userId, float[] questionEmbedding) {
        List<VectorSearchResult> results = vectorService.search(userId, questionEmbedding, 5);
        // #region debug-point vector-search-result
        Map<String, Object> payload = new HashMap<>();
        payload.put("stage", "vector-search-result");
        payload.put("resultCount", results.size());
        payload.put("topScore", results.isEmpty() ? null : results.get(0).getScore());
        reportDebug(payload);
        // #endregion
        if (results.isEmpty()) {
            return List.of();
        }
        List<Long> ids = results.stream().map(VectorSearchResult::getChunkId).toList();
        Map<Long, Chunk> chunks = chunkMapper.findByIds(ids, userId).stream()
                .collect(Collectors.toMap(Chunk::getId, Function.identity()));
        return results.stream()
                .map(result -> new ChunkScore(chunks.get(result.getChunkId()), result.getScore()))
                .filter(item -> item.chunk() != null)
                .toList();
    }

    private List<ChunkScore> searchByLocalHybrid(Long userId, String question, float[] questionEmbedding) {
        List<ChunkScore> scores = chunkMapper.findByUserId(userId).stream()
                .map(chunk -> scoreChunk(question, questionEmbedding, chunk))
                .sorted(Comparator.comparingDouble(ChunkScore::score).reversed())
                .limit(5)
                .toList();
        // #region debug-point local-hybrid-fallback
        Map<String, Object> payload = new HashMap<>();
        payload.put("stage", "local-hybrid-fallback");
        payload.put("question", preview(question, 120));
        payload.put("resultCount", scores.size());
        payload.put("topScore", scores.isEmpty() ? null : scores.get(0).score());
        payload.put("topChunkPreview", scores.isEmpty() ? "" : preview(scores.get(0).chunk().getContent(), 200));
        reportDebug(payload);
        // #endregion
        return scores;
    }

    private ChunkScore scoreChunk(String question, float[] questionEmbedding, Chunk chunk) {
        double keywordScore = SimilarityUtil.score(question, chunk.getContent());
        double vectorScore = VectorUtil.cosine(questionEmbedding, VectorUtil.deserialize(chunk.getEmbedding()));
        double mixedScore = keywordScore * 0.42 + Math.max(0, vectorScore) * 0.58;
        return new ChunkScore(chunk, mixedScore);
    }

    private String compactText(String text, int maxLength) {
        String normalized = cleanText(text);
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "。";
    }

    private String cleanText(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replaceAll("[`*_#>]+", " ")
                .replaceAll("\\b[\\w$-]+\\.(java|xml|yml|yaml|js|vue|md|sql)\\b", " ")
                .replaceAll("[\\p{So}\\p{Cn}]", " ")
                .replaceAll("\\s+", " ")
                .replaceAll("^[\\-•、，。；;:：\\s]+", "")
                .trim();
    }

    private String preserveText(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        String normalized = text
                .replaceAll("[\\t\\x0B\\f\\r]+", " ")
                .replaceAll("\\u00A0", " ")
                .replaceAll("[ ]{2,}", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "…";
    }

    private String stripNoiseLines(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replace("\r\n", "\n");
        for (Pattern pattern : NOISE_PATTERNS) {
            normalized = pattern.matcher(normalized).replaceAll("");
        }
        return normalized
                .replaceAll("[，。；;:：]{2,}", "。")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private String preview(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        String normalized = text.replace("\r", " ").replace("\n", " ").replaceAll("\\s+", " ").trim();
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "…";
    }

    private void reportDebug(Map<String, Object> payload) {
        String url = System.getenv("TRAE_DEBUGGER_URL");
        String sessionId = System.getenv("TRAE_DEBUGGER_SESSION_ID");
        if (!StringUtils.hasText(url) || !StringUtils.hasText(sessionId)) {
            return;
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("sessionId", sessionId);
            body.put("source", "backend-query");
            body.put("event", payload.getOrDefault("stage", "debug"));
            body.put("payload", payload);
            new org.springframework.web.client.RestTemplate().postForEntity(url + "/log", body, Void.class);
        } catch (Exception ignored) {
        }
    }

    private record ChunkScore(Chunk chunk, double score) {
    }

    private record QueryContext(String systemPrompt, String userPrompt, List<String> references, boolean empty) {
    }
}
