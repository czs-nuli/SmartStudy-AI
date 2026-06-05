package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.config.AiProperties;
import com.example.assistant.service.AiService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class AiServiceImpl implements AiService {

    private final AiProperties properties;
    private final RestTemplate restTemplate;

    public AiServiceImpl(AiProperties properties, RestTemplateBuilder restTemplateBuilder) {
        this.properties = properties;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .setReadTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        if (!enabled()) {
            return mockAnswer(userPrompt);
        }
        return callOpenAiCompatible(systemPrompt, userPrompt);
    }

    @Override
    public void chatStream(String systemPrompt, String userPrompt, Consumer<String> chunkConsumer) {
        if (!enabled()) {
            streamText(mockAnswer(userPrompt), chunkConsumer);
            return;
        }
        callOpenAiCompatibleStream(systemPrompt, userPrompt, chunkConsumer);
    }

    @Override
    public String provider() {
        return properties.getProvider();
    }

    @Override
    public String model() {
        return properties.getModel();
    }

    @Override
    public boolean enabled() {
        return !properties.isMock() && StringUtils.hasText(properties.getApiKey()) && StringUtils.hasText(properties.getBaseUrl());
    }

    private String callOpenAiCompatible(String systemPrompt, String userPrompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());

        Map<String, Object> body = buildRequestBody(systemPrompt, userPrompt, false);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(properties.getBaseUrl(), new HttpEntity<>(body, headers), Map.class);
            Map<?, ?> responseBody = response.getBody();
            if (responseBody == null || !(responseBody.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
                throw new BusinessException(500, "大模型返回内容为空");
            }
            Object first = choices.get(0);
            if (!(first instanceof Map<?, ?> firstChoice) || !(firstChoice.get("message") instanceof Map<?, ?> message)) {
                throw new BusinessException(500, "大模型响应格式异常");
            }
            Object content = message.get("content");
            return content == null ? "大模型未返回有效内容" : cleanAnswer(content.toString());
        } catch (RestClientException e) {
            throw new BusinessException(500, "调用大模型失败：" + e.getMessage());
        }
    }

    private void callOpenAiCompatibleStream(String systemPrompt, String userPrompt, Consumer<String> chunkConsumer) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());
        //#region debug-point real-api-stream-entry
        reportDebug(Map.of(
                "stage", "ai-stream-entry",
                "enabled", enabled(),
                "provider", safeText(properties.getProvider()),
                "model", safeText(properties.getModel()),
                "baseUrl", safeText(properties.getBaseUrl()),
                "systemPromptPreview", preview(systemPrompt, 220),
                "userPromptPreview", preview(userPrompt, 420)
        ));
        //#endregion
        restTemplate.execute(properties.getBaseUrl(), org.springframework.http.HttpMethod.POST, request -> {
            headers.forEach((name, values) -> values.forEach(value -> request.getHeaders().add(name, value)));
            Map<String, Object> body = buildRequestBody(systemPrompt, userPrompt, true);
            //#region debug-point real-api-request-body
            reportDebug(Map.of(
                    "stage", "ai-stream-request-body",
                    "stream", body.get("stream"),
                    "model", safeText(String.valueOf(body.get("model"))),
                    "messageCount", ((List<?>) body.get("messages")).size(),
                    "temperature", body.get("temperature"),
                    "maxTokens", body.get("max_tokens")
            ));
            //#endregion
            new com.fasterxml.jackson.databind.ObjectMapper().writeValue(request.getBody(), body);
        }, response -> {
            //#region debug-point real-api-response-status
            reportDebug(Map.of(
                    "stage", "ai-stream-response-status",
                    "status", response.getStatusCode().value(),
                    "statusText", safeText(response.getStatusText())
            ));
            //#endregion
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.startsWith("data:")) {
                        continue;
                    }
                    String data = line.substring(5).trim();
                    if (data.isBlank() || "[DONE]".equals(data)) {
                        continue;
                    }
                    String content = extractStreamContent(data);
                    //#region debug-point real-api-stream-chunk
                    reportDebug(Map.of(
                            "stage", "ai-stream-chunk",
                            "rawPreview", preview(data, 260),
                            "contentPreview", preview(content, 120)
                    ));
                    //#endregion
                    if (StringUtils.hasText(content)) {
                        chunkConsumer.accept(content);
                    }
                }
                return null;
            } catch (IOException e) {
                throw new BusinessException(500, "读取流式响应失败：" + e.getMessage());
            }
        });
    }

    private Map<String, Object> buildRequestBody(String systemPrompt, String userPrompt, boolean stream) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));

        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getModel());
        body.put("messages", messages);
        body.put("stream", stream);
        body.put("thinking", Map.of("type", "disabled"));
        body.put("temperature", 0.2);
        body.put("max_tokens", 512);
        return body;
    }

    private String extractStreamContent(String data) {
        try {
            Map<?, ?> event = new com.fasterxml.jackson.databind.ObjectMapper().readValue(data, Map.class);
            if (!(event.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
                return "";
            }
            Object first = choices.get(0);
            if (!(first instanceof Map<?, ?> firstChoice) || !(firstChoice.get("delta") instanceof Map<?, ?> delta)) {
                return "";
            }
            Object content = delta.get("content");
            return content == null ? "" : cleanStreamText(content.toString());
        } catch (IOException e) {
            return "";
        }
    }

    private void streamText(String text, Consumer<String> chunkConsumer) {
        for (String line : cleanAnswer(text).split("\\n")) {
            if (StringUtils.hasText(line)) {
                chunkConsumer.accept(line + "\n");
            }
        }
    }

    private String cleanStreamText(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replaceAll("[`*_#>]+", " ")
                .replaceAll("\\b[\\w$-]+\\.(java|xml|yml|yaml|js|vue|md|sql)\\b", " ")
                .replaceAll("[\\p{So}\\p{Cn}]", " ");
    }

    private String mockAnswer(String userPrompt) {
        String question = cleanText(extractAfter(userPrompt, "用户问题："));
        String context = extractBetween(userPrompt, "资料片段：", "用户问题：");
        List<String> points = question.contains("技术") ? List.of(
                "后端使用 Spring Boot、MyBatis、MySQL、Spring Security 和 JWT。",
                "前端使用 Vue3、Element Plus 和 Vite 构建交互页面。",
                "知识库问答使用 Embedding、RAG、Python FastAPI 和 FAISS。",
                "部署层使用 Docker Compose 管理前端、后端、MySQL 和向量服务。") : extractKeyPoints(context, question);
        StringBuilder builder = new StringBuilder();
        builder.append("结论：\n");
        if (question.contains("技术")) {
            builder.append("这个项目主要使用 Spring Boot、MyBatis、MySQL、Spring Security、JWT、Vue3、Element Plus、Python FastAPI、FAISS 和 Docker Compose，核心能力是基于 RAG 的知识库问答。\n\n");
        } else {
            builder.append("根据已上传资料，问题“").append(question.isBlank() ? "当前问题" : question).append("”可以从资料库中检索到相关依据，下面是简要归纳。\n\n");
        }
        builder.append("关键要点：\n");
        if (points.isEmpty()) {
            builder.append("1. 当前资料中有相关内容，但信息还不够集中。\n");
            builder.append("2. 建议补充更明确的资料后再次提问。\n");
        } else {
            for (int i = 0; i < points.size(); i++) {
                builder.append(i + 1).append(". ").append(points.get(i)).append("\n");
            }
        }
        builder.append("\n学习建议：\n");
        builder.append("建议先理解上面的结论，再按需展开参考片段查看依据。配置真实 AI Key 后，回答会更自然。");
        return cleanAnswer(builder.toString());
    }

    private String extractAfter(String text, String marker) {
        int index = text.lastIndexOf(marker);
        if (index < 0) {
            return "";
        }
        return compactText(text.substring(index + marker.length()), 80);
    }

    private String extractBetween(String text, String startMarker, String endMarker) {
        int start = text.indexOf(startMarker);
        int end = text.indexOf(endMarker);
        if (start < 0 || end <= start) {
            return text;
        }
        return text.substring(start + startMarker.length(), end);
    }

    private List<String> extractKeyPoints(String context, String question) {
        List<String> keywords = extractKeywords(question);
        return context.lines()
                .map(this::cleanText)
                .filter(StringUtils::hasText)
                .sorted((left, right) -> Integer.compare(scoreLine(right, keywords), scoreLine(left, keywords)))
                .map(line -> compactText(line, 88))
                .distinct()
                .limit(4)
                .toList();
    }

    private List<String> extractKeywords(String question) {
        String normalized = cleanText(question).toLowerCase();
        List<String> keywords = new ArrayList<>();
        for (String word : List.of("技术", "spring", "boot", "jwt", "mybatis", "mysql", "vue", "faiss", "rag", "embedding", "docker", "security", "python")) {
            if (normalized.contains(word)) {
                keywords.add(word);
            }
        }
        return keywords;
    }

    private int scoreLine(String line, List<String> keywords) {
        String normalized = line.toLowerCase();
        int score = 0;
        for (String keyword : keywords) {
            if (normalized.contains(keyword)) {
                score++;
            }
        }
        return score;
    }

    private String compactText(String text, int maxLength) {
        String normalized = cleanText(text);
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "。";
    }

    private String cleanAnswer(String text) {
        if (text == null) {
            return "";
        }
        return text.lines()
                .map(this::cleanText)
                .filter(StringUtils::hasText)
                .map(line -> line.replaceAll("^(结论|关键要点|学习建议)\\s*[:：]?$", "$1："))
                .distinct()
                .reduce((left, right) -> left + "\n" + right)
                .orElse("")
                .trim();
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

    private String safeText(String text) {
        return text == null ? "" : text;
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
            body.put("source", "backend-ai");
            body.put("event", payload.getOrDefault("stage", "debug"));
            body.put("payload", payload);
            restTemplate.postForEntity(url + "/log", body, Void.class);
        } catch (Exception ignored) {
        }
    }
}
