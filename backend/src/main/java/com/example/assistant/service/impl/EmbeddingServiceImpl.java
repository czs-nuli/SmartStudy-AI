package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.config.AiProperties;
import com.example.assistant.service.EmbeddingService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    private static final int MOCK_DIMENSION = 128;

    private final AiProperties properties;
    private final RestTemplate restTemplate;

    public EmbeddingServiceImpl(AiProperties properties, RestTemplateBuilder restTemplateBuilder) {
        this.properties = properties;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .setReadTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();
    }

    @Override
    public float[] embed(String text) {
        if (!enabled()) {
            return mockEmbedding(text);
        }
        return callOpenAiCompatibleEmbedding(text);
    }

    @Override
    public String provider() {
        return properties.getEmbeddingProvider();
    }

    @Override
    public String model() {
        return properties.getEmbeddingModel();
    }

    @Override
    public boolean enabled() {
        return !properties.isEmbeddingMock()
                && StringUtils.hasText(resolveEmbeddingApiKey())
                && StringUtils.hasText(properties.getEmbeddingBaseUrl());
    }

    private float[] callOpenAiCompatibleEmbedding(String text) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(resolveEmbeddingApiKey());

        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getEmbeddingModel());
        body.put("input", text == null ? "" : text);
        if (shouldUseCustomDimensions()) {
            body.put("dimensions", properties.getEmbeddingDimensions());
        }

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(properties.getEmbeddingBaseUrl(), new HttpEntity<>(body, headers), Map.class);
            Map<?, ?> responseBody = response.getBody();
            if (responseBody == null || !(responseBody.get("data") instanceof List<?> data) || data.isEmpty()) {
                throw new BusinessException(500, "Embedding 返回内容为空");
            }
            Object first = data.get(0);
            if (!(first instanceof Map<?, ?> firstItem) || !(firstItem.get("embedding") instanceof List<?> embeddingValues)) {
                throw new BusinessException(500, "Embedding 响应格式异常");
            }
            float[] vector = new float[embeddingValues.size()];
            for (int i = 0; i < embeddingValues.size(); i++) {
                Object value = embeddingValues.get(i);
                if (!(value instanceof Number number)) {
                    throw new BusinessException(500, "Embedding 向量格式异常");
                }
                vector[i] = number.floatValue();
            }
            return vector;
        } catch (RestClientException e) {
            throw new BusinessException(500, "调用 Embedding 模型失败：" + e.getMessage());
        }
    }

    private String resolveEmbeddingApiKey() {
        return StringUtils.hasText(properties.getEmbeddingApiKey())
                ? properties.getEmbeddingApiKey()
                : properties.getApiKey();
    }

    private boolean shouldUseCustomDimensions() {
        return "embedding-3".equalsIgnoreCase(properties.getEmbeddingModel())
                && properties.getEmbeddingDimensions() != null
                && properties.getEmbeddingDimensions() > 0;
    }

    private float[] mockEmbedding(String text) {
        float[] vector = new float[MOCK_DIMENSION];
        if (text == null || text.isBlank()) {
            return vector;
        }
        String normalized = text.toLowerCase().replaceAll("[^a-z0-9\\u4e00-\\u9fa5]", "");
        for (int i = 0; i < normalized.length(); i++) {
            addToken(vector, normalized.substring(i, i + 1), 1.0f);
        }
        for (int i = 0; i < normalized.length() - 1; i++) {
            addToken(vector, normalized.substring(i, i + 2), 1.6f);
        }
        normalize(vector);
        return vector;
    }

    private void addToken(float[] vector, String token, float weight) {
        int index = Math.floorMod(hash(token), vector.length);
        vector[index] += weight;
    }

    private int hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            String hex = HexFormat.of().formatHex(bytes, 0, 4);
            return (int) Long.parseLong(hex, 16);
        } catch (NoSuchAlgorithmException e) {
            return token.hashCode();
        }
    }

    private void normalize(float[] vector) {
        double norm = 0;
        for (float value : vector) {
            norm += value * value;
        }
        if (norm == 0) {
            return;
        }
        double sqrt = Math.sqrt(norm);
        for (int i = 0; i < vector.length; i++) {
            vector[i] = (float) (vector[i] / sqrt);
        }
    }
}
