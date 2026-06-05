package com.example.assistant.service.impl;

import com.example.assistant.dto.DashboardStats;
import com.example.assistant.mapper.ChunkMapper;
import com.example.assistant.mapper.DocumentMapper;
import com.example.assistant.mapper.NoteMapper;
import com.example.assistant.mapper.StudyPlanMapper;
import com.example.assistant.service.DashboardService;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final DocumentMapper documentMapper;
    private final ChunkMapper chunkMapper;
    private final NoteMapper noteMapper;
    private final StudyPlanMapper studyPlanMapper;

    public DashboardServiceImpl(DocumentMapper documentMapper, ChunkMapper chunkMapper, NoteMapper noteMapper, StudyPlanMapper studyPlanMapper) {
        this.documentMapper = documentMapper;
        this.chunkMapper = chunkMapper;
        this.noteMapper = noteMapper;
        this.studyPlanMapper = studyPlanMapper;
    }

    @Override
    public DashboardStats stats(Long userId) {
        return new DashboardStats(
                documentMapper.countByUserId(userId),
                chunkMapper.countByUserId(userId),
                noteMapper.countByUserId(userId),
                studyPlanMapper.countByUserId(userId),
                studyPlanMapper.countActiveByUserId(userId)
        );
    }
}
