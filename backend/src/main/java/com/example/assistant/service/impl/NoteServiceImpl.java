package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.dto.NoteDTO;
import com.example.assistant.entity.Note;
import com.example.assistant.mapper.NoteMapper;
import com.example.assistant.service.NoteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoteServiceImpl implements NoteService {

    private final NoteMapper noteMapper;

    public NoteServiceImpl(NoteMapper noteMapper) {
        this.noteMapper = noteMapper;
    }

    @Override
    @Transactional
    public Note create(Long userId, NoteDTO dto) {
        Note note = new Note();
        note.setUserId(userId);
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setTags(dto.getTags());
        note.setSourceType(dto.getSourceType());
        note.setSourceId(dto.getSourceId());
        noteMapper.insert(note);
        return noteMapper.findByIdAndUserId(note.getId(), userId);
    }

    @Override
    public List<Note> list(Long userId) {
        return noteMapper.findByUserId(userId);
    }

    @Override
    public List<Note> search(Long userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return noteMapper.findByUserId(userId);
        }
        return noteMapper.search(userId, keyword.trim());
    }

    @Override
    public String exportMarkdown(Long userId) {
        List<Note> notes = noteMapper.findByUserId(userId);
        StringBuilder builder = new StringBuilder("# SmartStudy AI 学习笔记导出\n\n");
        for (Note note : notes) {
            builder.append("## ").append(note.getTitle()).append("\n\n");
            if (note.getTags() != null && !note.getTags().isBlank()) {
                builder.append("标签：").append(note.getTags()).append("\n\n");
            }
            builder.append(note.getContent() == null ? "" : note.getContent()).append("\n\n---\n\n");
        }
        return builder.toString();
    }

    @Override
    @Transactional
    public Note update(Long userId, Long id, NoteDTO dto) {
        Note note = noteMapper.findByIdAndUserId(id, userId);
        if (note == null) {
            throw new BusinessException(404, "笔记不存在或无权修改");
        }
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setTags(dto.getTags());
        noteMapper.update(note);
        return noteMapper.findByIdAndUserId(id, userId);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        int rows = noteMapper.deleteByIdAndUserId(id, userId);
        if (rows == 0) {
            throw new BusinessException(404, "笔记不存在或无权删除");
        }
    }
}
