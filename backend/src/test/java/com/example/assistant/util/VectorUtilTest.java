package com.example.assistant.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorUtilTest {

    @Test
    void serializeAndDeserializeShouldKeepVectorValues() {
        float[] vector = new float[]{0.1f, 0.2f, 0.3f};
        float[] restored = VectorUtil.deserialize(VectorUtil.serialize(vector));
        assertArrayEquals(vector, restored, 0.000001f);
    }

    @Test
    void cosineShouldReturnHighScoreForSameVector() {
        float[] vector = new float[]{1f, 2f, 3f};
        assertEquals(1.0, VectorUtil.cosine(vector, vector), 0.000001);
    }

    @Test
    void cosineShouldReturnZeroForInvalidVector() {
        assertEquals(0, VectorUtil.cosine(new float[]{1f}, new float[]{1f, 2f}));
        assertEquals(0, VectorUtil.cosine(new float[0], new float[0]));
    }

    @Test
    void cosineShouldRankSimilarVectorHigher() {
        float[] base = new float[]{1f, 0f, 0f};
        float[] similar = new float[]{0.9f, 0.1f, 0f};
        float[] different = new float[]{0f, 1f, 0f};
        assertTrue(VectorUtil.cosine(base, similar) > VectorUtil.cosine(base, different));
    }
}
