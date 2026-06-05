package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.common.UserContext;
import com.example.assistant.dto.DocumentUploadDTO;
import com.example.assistant.dto.DocumentUploadResponse;
import com.example.assistant.entity.Chunk;
import com.example.assistant.entity.Document;
import com.example.assistant.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/document")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload-text")
    public Result<DocumentUploadResponse> uploadText(@Valid @RequestBody DocumentUploadDTO dto) {
        return Result.success(documentService.upload(UserContext.requireUserId(), dto));
    }

    @PostMapping("/upload-file")
    public Result<DocumentUploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        return Result.success(documentService.uploadFile(UserContext.requireUserId(), file));
    }

    @GetMapping("/list")
    public Result<List<Document>> list() {
        return Result.success(documentService.list(UserContext.requireUserId()));
    }

    @GetMapping("/search")
    public Result<List<Document>> search(@RequestParam(required = false) String keyword) {
        return Result.success(documentService.search(UserContext.requireUserId(), keyword));
    }

    @GetMapping("/{id}")
    public Result<Document> detail(@PathVariable Long id) {
        return Result.success(documentService.detail(UserContext.requireUserId(), id));
    }

    @GetMapping("/{id}/chunks")
    public Result<List<Chunk>> chunks(@PathVariable Long id) {
        return Result.success(documentService.chunks(UserContext.requireUserId(), id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        documentService.delete(UserContext.requireUserId(), id);
        return Result.success();
    }
}
