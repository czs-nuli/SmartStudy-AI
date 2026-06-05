package com.example.assistant.dto;

public class VectorSearchResult {

    private Long chunkId;
    private Double score;

    public VectorSearchResult(Long chunkId, Double score) {
        this.chunkId = chunkId;
        this.score = score;
    }

    public Long getChunkId() {
        return chunkId;
    }

    public void setChunkId(Long chunkId) {
        this.chunkId = chunkId;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}
