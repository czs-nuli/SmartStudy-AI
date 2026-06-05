package com.example.assistant.service.impl;

import com.example.assistant.entity.Chunk;
import com.example.assistant.mapper.ChunkMapper;
import com.example.assistant.service.VectorService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(10)
public class VectorIndexInitializer implements ApplicationRunner {

    private final ChunkMapper chunkMapper;
    private final VectorService vectorService;

    public VectorIndexInitializer(ChunkMapper chunkMapper, VectorService vectorService) {
        this.chunkMapper = chunkMapper;
        this.vectorService = vectorService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!vectorService.enabled()) {
            return;
        }
        List<Chunk> chunks = chunkMapper.findAllWithEmbedding();
        if (!chunks.isEmpty()) {
            vectorService.rebuild(chunks);
        }
    }
}
