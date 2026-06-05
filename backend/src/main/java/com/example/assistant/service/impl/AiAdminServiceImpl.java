package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.dto.AiStatus;
import com.example.assistant.entity.Chunk;
import com.example.assistant.mapper.ChunkMapper;
import com.example.assistant.service.AiAdminService;
import com.example.assistant.service.AiService;
import com.example.assistant.service.EmbeddingService;
import com.example.assistant.service.VectorService;
import com.example.assistant.util.VectorUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AiAdminServiceImpl implements AiAdminService {

    private final AiService aiService;
    private final EmbeddingService embeddingService;
    private final ChunkMapper chunkMapper;
    private final VectorService vectorService;

    public AiAdminServiceImpl(AiService aiService, EmbeddingService embeddingService, ChunkMapper chunkMapper,
            VectorService vectorService) {
        this.aiService = aiService;
        this.embeddingService = embeddingService;
        this.chunkMapper = chunkMapper;
        this.vectorService = vectorService;
    }

    @Override
    public AiStatus currentStatus() {
        return new AiStatus(
                aiService.provider(),
                aiService.model(),
                aiService.enabled(),
                embeddingService.provider(),
                embeddingService.model(),
                embeddingService.enabled());
    }

    @Override
    @Transactional
    public int refreshAllChunkEmbeddings() {
        if (!embeddingService.enabled()) {
            throw new BusinessException(400, "当前 Embedding 仍未启用，请先配置真实 Embedding 参数");
        }
        List<Chunk> chunks = chunkMapper.findAllWithEmbedding();
        if (chunks.isEmpty()) {
            return 0;
        }
        for (Chunk chunk : chunks) {
            String embedding = VectorUtil.serialize(embeddingService.embed(chunk.getContent()));
            chunkMapper.updateEmbedding(chunk.getId(), embedding);
            chunk.setEmbedding(embedding);
        }
        vectorService.rebuild(chunks);
        return chunks.size();
    }
}
