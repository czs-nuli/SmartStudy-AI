package com.example.assistant.dto;

import java.util.List;

public class QueryResponse {

    private String answer;
    private List<String> references;

    public QueryResponse(String answer, List<String> references) {
        this.answer = answer;
        this.references = references;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<String> getReferences() {
        return references;
    }

    public void setReferences(List<String> references) {
        this.references = references;
    }
}
