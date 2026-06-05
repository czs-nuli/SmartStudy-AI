package com.example.assistant.service;

import com.example.assistant.dto.DocumentUploadDTO;
import com.example.assistant.dto.DocumentUploadResponse;
import com.example.assistant.entity.Chunk;
import com.example.assistant.entity.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {

    DocumentUploadResponse upload(Long userId, DocumentUploadDTO dto);

    DocumentUploadResponse uploadFile(Long userId, MultipartFile file);

    List<Document> list(Long userId);

    List<Document> search(Long userId, String keyword);

    Document detail(Long userId, Long documentId);

    List<Chunk> chunks(Long userId, Long documentId);

    void delete(Long userId, Long documentId);
}
