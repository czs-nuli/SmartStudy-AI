package com.example.assistant.service.impl;

import com.example.assistant.config.AiProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EmbeddingServiceImplTest {

    @Test
    void mockEmbeddingShouldReturnStableVector() {
        AiProperties properties = new AiProperties();
        properties.setEmbeddingProvider("mock");
        EmbeddingServiceImpl service = new EmbeddingServiceImpl(properties, new RestTemplateBuilder());

        float[] first = service.embed("Spring Boot JWT 鉴权");
        float[] second = service.embed("Spring Boot JWT 鉴权");

        assertEquals(128, first.length);
        assertEquals(first.length, second.length);
        for (int i = 0; i < first.length; i++) {
            assertEquals(first[i], second[i], 0.000001f);
        }
    }

    @Test
    void mockProviderShouldNotBeRealEnabled() {
        AiProperties properties = new AiProperties();
        properties.setEmbeddingProvider("mock");
        EmbeddingServiceImpl service = new EmbeddingServiceImpl(properties, new RestTemplateBuilder());

        assertFalse(service.enabled());
        assertEquals("mock", service.provider());
    }
}
