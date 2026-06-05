package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.common.UserContext;
import com.example.assistant.dto.StudyPlanDTO;
import com.example.assistant.entity.StudyPlan;
import com.example.assistant.service.StudyPlanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/study-plan")
public class StudyPlanController {

    private final StudyPlanService studyPlanService;

    public StudyPlanController(StudyPlanService studyPlanService) {
        this.studyPlanService = studyPlanService;
    }

    @PostMapping
    public Result<StudyPlan> create(@Valid @RequestBody StudyPlanDTO dto) {
        return Result.success(studyPlanService.create(UserContext.requireUserId(), dto));
    }

    @GetMapping("/list")
    public Result<List<StudyPlan>> list() {
        return Result.success(studyPlanService.list(UserContext.requireUserId()));
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        studyPlanService.complete(UserContext.requireUserId(), id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studyPlanService.delete(UserContext.requireUserId(), id);
        return Result.success();
    }
}
