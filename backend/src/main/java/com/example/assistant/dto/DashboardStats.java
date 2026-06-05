package com.example.assistant.dto;

public class DashboardStats {

    private Integer documentCount;
    private Integer chunkCount;
    private Integer noteCount;
    private Integer planCount;
    private Integer activePlanCount;
    private Integer knowledgeScore;

    public DashboardStats(Integer documentCount, Integer chunkCount, Integer noteCount, Integer planCount, Integer activePlanCount) {
        this.documentCount = documentCount;
        this.chunkCount = chunkCount;
        this.noteCount = noteCount;
        this.planCount = planCount;
        this.activePlanCount = activePlanCount;
        this.knowledgeScore = Math.min(99, 35 + documentCount * 8 + chunkCount * 2 + noteCount * 6 + planCount * 5);
    }

    public Integer getDocumentCount() { return documentCount; }
    public void setDocumentCount(Integer documentCount) { this.documentCount = documentCount; }
    public Integer getChunkCount() { return chunkCount; }
    public void setChunkCount(Integer chunkCount) { this.chunkCount = chunkCount; }
    public Integer getNoteCount() { return noteCount; }
    public void setNoteCount(Integer noteCount) { this.noteCount = noteCount; }
    public Integer getPlanCount() { return planCount; }
    public void setPlanCount(Integer planCount) { this.planCount = planCount; }
    public Integer getActivePlanCount() { return activePlanCount; }
    public void setActivePlanCount(Integer activePlanCount) { this.activePlanCount = activePlanCount; }
    public Integer getKnowledgeScore() { return knowledgeScore; }
    public void setKnowledgeScore(Integer knowledgeScore) { this.knowledgeScore = knowledgeScore; }
}
