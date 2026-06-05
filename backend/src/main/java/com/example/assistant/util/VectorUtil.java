package com.example.assistant.util;

import java.util.Arrays;
import java.util.stream.Collectors;

public class VectorUtil {

    private VectorUtil() {
    }

    public static String serialize(float[] vector) {
        if (vector == null || vector.length == 0) {
            return "";
        }
        return Arrays.stream(toDoubleArray(vector))
                .mapToObj(value -> String.format(java.util.Locale.US, "%.6f", value))
                .collect(Collectors.joining(","));
    }

    public static float[] deserialize(String value) {
        if (value == null || value.isBlank()) {
            return new float[0];
        }
        String[] parts = value.split(",");
        float[] vector = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vector[i] = Float.parseFloat(parts[i]);
        }
        return vector;
    }

    public static double cosine(float[] left, float[] right) {
        if (left == null || right == null || left.length == 0 || right.length == 0 || left.length != right.length) {
            return 0;
        }
        double dot = 0;
        double leftNorm = 0;
        double rightNorm = 0;
        for (int i = 0; i < left.length; i++) {
            dot += left[i] * right[i];
            leftNorm += left[i] * left[i];
            rightNorm += right[i] * right[i];
        }
        if (leftNorm == 0 || rightNorm == 0) {
            return 0;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private static double[] toDoubleArray(float[] vector) {
        double[] result = new double[vector.length];
        for (int i = 0; i < vector.length; i++) {
            result[i] = vector[i];
        }
        return result;
    }
}
