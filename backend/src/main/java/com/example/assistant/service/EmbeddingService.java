package com.example.assistant.service;

public interface EmbeddingService {

    float[] embed(String text);

    String provider();

    String model();

    boolean enabled();
}
