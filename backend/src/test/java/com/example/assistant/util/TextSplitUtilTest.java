package com.example.assistant.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextSplitUtilTest {

    @Test
    void splitShouldReturnEmptyListWhenTextIsBlank() {
        assertTrue(TextSplitUtil.split("   ").isEmpty());
    }

    @Test
    void splitShouldKeepShortTextAsOneChunk() {
        List<String> chunks = TextSplitUtil.split("Spring Boot 是一个快速开发框架");
        assertEquals(1, chunks.size());
        assertEquals("Spring Boot 是一个快速开发框架", chunks.get(0));
    }

    @Test
    void splitShouldCreateMultipleChunksForLongText() {
        String text = "知识库".repeat(300);
        List<String> chunks = TextSplitUtil.split(text);
        assertFalse(chunks.isEmpty());
        assertTrue(chunks.size() > 1);
    }
}
