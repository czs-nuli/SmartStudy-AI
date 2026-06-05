package com.example.assistant.service;

import com.example.assistant.dto.AiStatus;

public interface AiAdminService {

    AiStatus currentStatus();

    int refreshAllChunkEmbeddings();
}
