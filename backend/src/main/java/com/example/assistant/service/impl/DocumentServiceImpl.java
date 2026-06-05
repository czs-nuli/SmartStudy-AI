package com.example.assistant.service.impl;

import com.example.assistant.common.BusinessException;
import com.example.assistant.dto.DocumentUploadDTO;
import com.example.assistant.dto.DocumentUploadResponse;
import com.example.assistant.entity.Chunk;
import com.example.assistant.entity.Document;
import com.example.assistant.mapper.ChunkMapper;
import com.example.assistant.mapper.DocumentMapper;
import com.example.assistant.mapper.UserMapper;
import com.example.assistant.service.DocumentService;
import com.example.assistant.service.EmbeddingService;
import com.example.assistant.service.VectorService;
import com.example.assistant.util.DocumentParseUtil;
import com.example.assistant.util.TextSplitUtil;
import com.example.assistant.util.VectorUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentMapper documentMapper;
    private final ChunkMapper chunkMapper;
    private final UserMapper userMapper;
    private final EmbeddingService embeddingService;
    private final VectorService vectorService;

    public DocumentServiceImpl(DocumentMapper documentMapper, ChunkMapper chunkMapper, UserMapper userMapper,
            EmbeddingService embeddingService, VectorService vectorService) {
        this.documentMapper = documentMapper;
        this.chunkMapper = chunkMapper;
        this.userMapper = userMapper;
        this.embeddingService = embeddingService;
        this.vectorService = vectorService;
    }

    @Override
    @Transactional
    public DocumentUploadResponse upload(Long userId, DocumentUploadDTO dto) {
        return saveDocument(userId, dto.getTitle(), null, "TEXT", (long) dto.getContent().length(), dto.getContent());
    }

    @Override
    @Transactional
    public DocumentUploadResponse uploadFile(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }
        String filename = file.getOriginalFilename() == null ? "未命名文件" : file.getOriginalFilename();
        String content = DocumentParseUtil.parse(file);
        String fileType = DocumentParseUtil.getFileType(filename);
        return saveDocument(userId, filename, null, fileType, file.getSize(), content);
    }

    @Override
    public List<Document> list(Long userId) {
        checkUser(userId);
        return documentMapper.findByUserId(userId);
    }

    @Override
    public List<Document> search(Long userId, String keyword) {
        checkUser(userId);
        if (keyword == null || keyword.isBlank()) {
            return documentMapper.findByUserId(userId);
        }
        return documentMapper.search(userId, keyword.trim());
    }

    @Override
    public Document detail(Long userId, Long documentId) {
        checkUser(userId);
        Document document = documentMapper.findById(documentId);
        if (document == null || !document.getUserId().equals(userId)) {
            throw new BusinessException(404, "文档不存在或无权查看");
        }
        return document;
    }

    @Override
    public List<Chunk> chunks(Long userId, Long documentId) {
        detail(userId, documentId);
        return chunkMapper.findByDocumentIdAndUserId(documentId, userId);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long documentId) {
        chunkMapper.deleteByDocumentIdAndUserId(documentId, userId);
        vectorService.deleteByDocument(userId, documentId);
        int rows = documentMapper.deleteByIdAndUserId(documentId, userId);
        if (rows == 0) {
            throw new BusinessException(404, "文档不存在或无权删除");
        }
    }

    private DocumentUploadResponse saveDocument(Long userId, String fileName, String filePath, String fileType,
            Long fileSize, String content) {
        checkUser(userId);
        List<String> texts = TextSplitUtil.split(content);
        if (texts.isEmpty()) {
            throw new BusinessException(400, "文档内容不能为空或无法解析出文本");
        }

        Document document = new Document();
        document.setUserId(userId);
        document.setFileName(fileName);
        document.setFilePath(filePath);
        document.setFileType(fileType);
        document.setFileSize(fileSize);
        document.setStatus("PARSED");
        document.setContent(content);
        document.setChunkCount(texts.size());
        documentMapper.insert(document);

        List<Chunk> chunks = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            Chunk chunk = new Chunk();
            chunk.setDocumentId(document.getId());
            chunk.setUserId(userId);
            chunk.setContent(texts.get(i));
            chunk.setEmbedding(VectorUtil.serialize(embeddingService.embed(texts.get(i))));
            chunk.setChunkIndex(i);
            chunks.add(chunk);
        }
        chunkMapper.insertBatch(chunks);
        List<Chunk> savedChunks = chunkMapper.findByDocumentIdAndUserId(document.getId(), userId);
        vectorService.upsert(savedChunks);
        return new DocumentUploadResponse(document.getId(), chunks.size());
    }

    private void checkUser(Long userId) {
        if (userMapper.findById(userId) == null) {
            throw new BusinessException(404, "用户不存在");
        }
    }
}
