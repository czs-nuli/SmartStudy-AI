package com.example.assistant.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SimilarityUtilTest {

    @Test
    void scoreShouldBePositiveWhenQuestionMatchesContent() {
        double score = SimilarityUtil.score("JWT 有什么作用", "JWT 用于登录认证，可以在请求头中携带用户身份信息。");
        assertTrue(score > 0);
    }

    @Test
    void scoreShouldBeZeroWhenQuestionIsBlank() {
        double score = SimilarityUtil.score("", "JWT 用于登录认证");
        assertTrue(score == 0);
    }
}
