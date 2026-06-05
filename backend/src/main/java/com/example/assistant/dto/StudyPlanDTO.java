package com.example.assistant.dto;

import jakarta.validation.constraints.NotBlank;

public class StudyPlanDTO {

    @NotBlank(message = "学习目标不能为空")
    private String goal;

    private String level;

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
}
