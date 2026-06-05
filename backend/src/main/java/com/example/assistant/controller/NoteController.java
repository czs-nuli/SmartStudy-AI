package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.common.UserContext;
import com.example.assistant.dto.NoteDTO;
import com.example.assistant.entity.Note;
import com.example.assistant.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/note")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    public Result<Note> create(@Valid @RequestBody NoteDTO dto) {
        return Result.success(noteService.create(UserContext.requireUserId(), dto));
    }

    @GetMapping("/list")
    public Result<List<Note>> list() {
        return Result.success(noteService.list(UserContext.requireUserId()));
    }

    @GetMapping("/search")
    public Result<List<Note>> search(@RequestParam(required = false) String keyword) {
        return Result.success(noteService.search(UserContext.requireUserId(), keyword));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportMarkdown() {
        byte[] content = noteService.exportMarkdown(UserContext.requireUserId()).getBytes(StandardCharsets.UTF_8);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename("smartstudy-notes.md", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8"))
                .body(content);
    }

    @PutMapping("/{id}")
    public Result<Note> update(@PathVariable Long id, @Valid @RequestBody NoteDTO dto) {
        return Result.success(noteService.update(UserContext.requireUserId(), id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noteService.delete(UserContext.requireUserId(), id);
        return Result.success();
    }
}
