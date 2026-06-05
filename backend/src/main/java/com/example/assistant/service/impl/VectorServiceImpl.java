package com.example.assistant.service.impl;

import com.example.assistant.config.VectorProperties;
import com.example.assistant.dto.VectorSearchResult;
import com.example.assistant.entity.Chunk;
import com.example.assistant.service.VectorService;
import com.example.assistant.util.VectorUtil;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VectorServiceImpl implements VectorService {

    private final VectorProperties properties;
    private final RestTemplate restTemplate;

    public VectorServiceImpl(VectorProperties properties, RestTemplateBuilder restTemplateBuilder) {
        this.properties = properties;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(20))
                .build();
    }

    @Override
    public void upsert(List<Chunk> chunks) {
        if (!enabled() || chunks == null || chunks.isEmpty()) {
            return;
        }
        List<Map<String, Object>> vectors = new ArrayList<>();
        for (Chunk chunk : chunks) {
            Map<String, Object> item = new HashMap<>();
            item.put("chunkId", chunk.getId());
            item.put("documentId", chunk.getDocumentId());
            item.put("userId", chunk.getUserId());
            item.put("chunkIndex", chunk.getChunkIndex());
            item.put("embedding", toList(VectorUtil.deserialize(chunk.getEmbedding())));
            vectors.add(item);
        }
        Map<String, Object> body = Map.of("vectors", vectors);
        try {
            restTemplate.postForEntity(properties.getServiceUrl() + "/upsert", body, Map.class);
        } catch (RestClientException ignored) {
        }
    }

    @Override
    public List<VectorSearchResult> search(Long userId, float[] embedding, int topK) {
        if (!enabled() || embedding == null || embedding.length == 0) {
            return List.of();
        }
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("embedding", toList(embedding));
        body.put("topK", topK);
        try {
            Map<?, ?> response = restTemplate.postForObject(properties.getServiceUrl() + "/search", body, Map.class);
            if (response == null || !(response.get("chunks") instanceof List<?> chunks)) {
                return List.of();
            }
            List<VectorSearchResult> results = new ArrayList<>();
            for (Object item : chunks) {
                if (!(item instanceof Map<?, ?> map)) {
                    continue;
                }
                Object chunkId = map.get("chunkId");
                Object score = map.get("score");
                if (chunkId instanceof Number chunkNumber && score instanceof Number scoreNumber) {
                    results.add(new VectorSearchResult(chunkNumber.longValue(), scoreNumber.doubleValue()));
                }
            }
            return results;
        } catch (RestClientException e) {
            return List.of();
        }
    }

    @Override
    public void deleteByDocument(Long userId, Long documentId) {
        if (!enabled()) {
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("documentId", documentId);
        try {
            restTemplate.postForEntity(properties.getServiceUrl() + "/delete", body, Map.class);
        } catch (RestClientException ignored) {
        }
    }

    @Override
    public void rebuild(List<Chunk> chunks) {
        upsert(chunks);
        if (!enabled()) {
            return;
        }
        try {
            restTemplate.postForEntity(properties.getServiceUrl() + "/rebuild", Map.of(), Map.class);
        } catch (RestClientException ignored) {
        }
    }

    @Override
    public boolean enabled() {
        return properties.isEnabled() && properties.getServiceUrl() != null && !properties.getServiceUrl().isBlank();
    }

    private List<Float> toList(float[] vector) {
        List<Float> values = new ArrayList<>();
        for (float value : vector) {
            values.add(value);
        }
        return values;
    }
}
