package com.example.assistant.service;

import com.example.assistant.dto.VectorSearchResult;
import com.example.assistant.entity.Chunk;

import java.util.List;

public interface VectorService {

    void upsert(List<Chunk> chunks);

    List<VectorSearchResult> search(Long userId, float[] embedding, int topK);

    void deleteByDocument(Long userId, Long documentId);

    void rebuild(List<Chunk> chunks);

    boolean enabled();
}
