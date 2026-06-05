package com.example.assistant.util;

import java.util.ArrayList;
import java.util.List;

public class TextSplitUtil {

    private static final int CHUNK_SIZE = 500;
    private static final int OVERLAP_SIZE = 80;

    public static List<String> split(String text) {
        String normalized = text == null ? "" : text.trim().replaceAll("\\s+", " ");
        List<String> chunks = new ArrayList<>();
        if (normalized.isEmpty()) {
            return chunks;
        }

        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + CHUNK_SIZE, normalized.length());
            chunks.add(normalized.substring(start, end));
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(0, end - OVERLAP_SIZE);
        }
        return chunks;
    }
}
