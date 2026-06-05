package com.example.assistant.service;

import java.util.function.Consumer;

public interface AiService {

    String chat(String systemPrompt, String userPrompt);

    void chatStream(String systemPrompt, String userPrompt, Consumer<String> chunkConsumer);

    String provider();

    String model();

    boolean enabled();
}
