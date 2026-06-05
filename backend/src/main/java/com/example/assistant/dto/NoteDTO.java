package com.example.assistant.dto;

import jakarta.validation.constraints.NotBlank;

public class NoteDTO {

    @NotBlank(message = "笔记标题不能为空")
    private String title;

    private String content;
    private String tags;
    private String sourceType;
    private Long sourceId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }
}
