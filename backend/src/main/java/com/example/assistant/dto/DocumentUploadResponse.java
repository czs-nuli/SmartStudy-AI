package com.example.assistant.dto;

public class DocumentUploadResponse {

    private Long documentId;
    private Integer chunkCount;

    public DocumentUploadResponse(Long documentId, Integer chunkCount) {
        this.documentId = documentId;
        this.chunkCount = chunkCount;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public Integer getChunkCount() {
        return chunkCount;
    }

    public void setChunkCount(Integer chunkCount) {
        this.chunkCount = chunkCount;
    }
}
