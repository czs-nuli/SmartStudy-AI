package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.dto.StudyPlanDTO;
import com.example.assistant.entity.StudyPlan;
import com.example.assistant.mapper.StudyPlanMapper;
import com.example.assistant.service.AiService;
import com.example.assistant.service.StudyPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudyPlanServiceImpl implements StudyPlanService {

    private final StudyPlanMapper studyPlanMapper;
    private final AiService aiService;

    public StudyPlanServiceImpl(StudyPlanMapper studyPlanMapper, AiService aiService) {
        this.studyPlanMapper = studyPlanMapper;
        this.aiService = aiService;
    }

    @Override
    @Transactional
    public StudyPlan create(Long userId, StudyPlanDTO dto) {
        StudyPlan plan = new StudyPlan();
        plan.setUserId(userId);
        plan.setGoal(dto.getGoal());
        plan.setLevel(dto.getLevel());
        plan.setContent(generatePlan(dto.getGoal(), dto.getLevel()));
        plan.setStatus("ACTIVE");
        studyPlanMapper.insert(plan);
        return plan;
    }

    @Override
    public List<StudyPlan> list(Long userId) {
        return studyPlanMapper.findByUserId(userId);
    }

    @Override
    @Transactional
    public void complete(Long userId, Long id) {
        int rows = studyPlanMapper.updateStatus(id, userId, "COMPLETED");
        if (rows == 0) {
            throw new BusinessException(404, "学习计划不存在或无权操作");
        }
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        int rows = studyPlanMapper.deleteByIdAndUserId(id, userId);
        if (rows == 0) {
            throw new BusinessException(404, "学习计划不存在或无权删除");
        }
    }

    private String generatePlan(String goal, String level) {
        String baseLevel = level == null || level.isBlank() ? "基础一般" : level;
        String systemPrompt = "你是 SmartStudy AI 学习规划师。请根据用户目标生成可执行学习计划。要求：分阶段、可落地、有复盘建议，输出中文。";
        String userPrompt = "学习目标：" + goal + "\n当前水平：" + baseLevel + "\n请生成一份 4 个阶段的学习计划，每个阶段包含重点任务和产出物。";
        return aiService.chat(systemPrompt, userPrompt);
    }
}
