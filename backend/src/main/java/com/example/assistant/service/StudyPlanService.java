package com.example.assistant.service;

import com.example.assistant.dto.StudyPlanDTO;
import com.example.assistant.entity.StudyPlan;

import java.util.List;

public interface StudyPlanService {

    StudyPlan create(Long userId, StudyPlanDTO dto);

    List<StudyPlan> list(Long userId);

    void complete(Long userId, Long id);

    void delete(Long userId, Long id);
}
