package com.example.assistant.service;

import com.example.assistant.dto.NoteDTO;
import com.example.assistant.entity.Note;

import java.util.List;

public interface NoteService {

    Note create(Long userId, NoteDTO dto);

    List<Note> list(Long userId);

    List<Note> search(Long userId, String keyword);

    String exportMarkdown(Long userId);

    Note update(Long userId, Long id, NoteDTO dto);

    void delete(Long userId, Long id);
}
