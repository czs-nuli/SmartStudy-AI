package com.example.assistant.util;

import java.util.HashSet;
import java.util.Set;

public class SimilarityUtil {

    public static double score(String question, String content) {
        Set<String> questionTokens = tokenize(question);
        Set<String> contentTokens = tokenize(content);
        if (questionTokens.isEmpty() || contentTokens.isEmpty()) {
            return 0;
        }

        int hit = 0;
        for (String token : questionTokens) {
            if (contentTokens.contains(token) || content.contains(token)) {
                hit++;
            }
        }
        double keywordScore = hit * 1.0 / questionTokens.size();
        double lengthScore = Math.min(1.0, content.length() / 300.0);
        return keywordScore * 0.85 + lengthScore * 0.15;
    }

    private static Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>();
        if (text == null || text.isBlank()) {
            return tokens;
        }

        String normalized = text.toLowerCase().replaceAll("[^a-z0-9\\u4e00-\\u9fa5]", "");
        for (int i = 0; i < normalized.length(); i++) {
            tokens.add(String.valueOf(normalized.charAt(i)));
        }
        for (int i = 0; i < normalized.length() - 1; i++) {
            tokens.add(normalized.substring(i, i + 2));
        }
        return tokens;
    }
}
