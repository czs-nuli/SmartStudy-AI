package com.example.assistant.service.impl;

import com.example.assistant.dto.QueryDTO;
import com.example.assistant.dto.QueryResponse;
import com.example.assistant.entity.Chunk;
import com.example.assistant.entity.User;
import com.example.assistant.mapper.ChunkMapper;
import com.example.assistant.mapper.UserMapper;
import com.example.assistant.service.AiService;
import com.example.assistant.service.EmbeddingService;
import com.example.assistant.service.VectorService;
import com.example.assistant.util.VectorUtil;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QueryServiceImplTest {

    @Test
    void queryShouldFallbackToLocalHybridWhenVectorServiceReturnsEmpty() {
        ChunkMapper chunkMapper = mock(ChunkMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        AiService aiService = mock(AiService.class);
        EmbeddingService embeddingService = mock(EmbeddingService.class);
        VectorService vectorService = mock(VectorService.class);

        Chunk springChunk = chunk(1L, "Spring Boot 支持快速构建 Java Web 应用，并集成 JWT 鉴权。", new float[] { 1f, 0f, 0f });
        Chunk mysqlChunk = chunk(2L, "MySQL 是关系型数据库，适合保存用户、文档和笔记数据。", new float[] { 0f, 1f, 0f });

        when(userMapper.findById(1L)).thenReturn(new User());
        when(embeddingService.embed("Spring Boot 如何做鉴权？")).thenReturn(new float[] { 1f, 0f, 0f });
        when(vectorService.search(anyLong(), any(), anyInt())).thenReturn(List.of());
        when(chunkMapper.findByUserId(1L)).thenReturn(List.of(mysqlChunk, springChunk));
        when(aiService.chat(any(), any())).thenReturn("可以使用 Spring Security 和 JWT 实现鉴权。");

        QueryServiceImpl service = new QueryServiceImpl(chunkMapper, userMapper, aiService, embeddingService,
                vectorService);
        QueryDTO dto = new QueryDTO();
        dto.setQuestion("Spring Boot 如何做鉴权？");
        QueryResponse response = service.query(1L, dto);

        assertEquals("可以使用 Spring Security 和 JWT 实现鉴权。", response.getAnswer());
        assertEquals(2, response.getReferences().size());
        assertTrue(response.getReferences().get(0).contains("Spring Boot"));
    }

    @Test
    void queryShouldReturnFriendlyMessageWhenNoChunkMatched() {
        ChunkMapper chunkMapper = mock(ChunkMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        AiService aiService = mock(AiService.class);
        EmbeddingService embeddingService = mock(EmbeddingService.class);
        VectorService vectorService = mock(VectorService.class);

        when(userMapper.findById(1L)).thenReturn(new User());
        when(embeddingService.embed("没有资料的问题")).thenReturn(new float[] { 1f, 0f, 0f });
        when(vectorService.search(anyLong(), any(), anyInt())).thenReturn(List.of());
        when(chunkMapper.findByUserId(1L)).thenReturn(List.of());

        QueryServiceImpl service = new QueryServiceImpl(chunkMapper, userMapper, aiService, embeddingService,
                vectorService);
        QueryDTO dto = new QueryDTO();
        dto.setQuestion("没有资料的问题");
        QueryResponse response = service.query(1L, dto);

        assertEquals("当前知识库中没有找到相关内容，请先上传学习资料。", response.getAnswer());
        assertTrue(response.getReferences().isEmpty());
    }

    @Test
    void queryShouldStripNotificationNoiseFromReferences() {
        ChunkMapper chunkMapper = mock(ChunkMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        AiService aiService = mock(AiService.class);
        EmbeddingService embeddingService = mock(EmbeddingService.class);
        VectorService vectorService = mock(VectorService.class);

        Chunk noticeChunk = chunk(1L, "全体同学：\n为进一步提升教育教学质量，我校将于4月22日至25日开展本科教学工作诊断评估。", new float[] { 1f, 0f, 0f });

        when(userMapper.findById(1L)).thenReturn(new User());
        when(embeddingService.embed("什么时候开展本科教学工作诊断评估工作")).thenReturn(new float[] { 1f, 0f, 0f });
        when(vectorService.search(anyLong(), any(), anyInt())).thenReturn(List.of());
        when(chunkMapper.findByUserId(1L)).thenReturn(List.of(noticeChunk));
        when(aiService.chat(any(), any())).thenReturn("**开展时间：4月22日至25日**");

        QueryServiceImpl service = new QueryServiceImpl(chunkMapper, userMapper, aiService, embeddingService,
                vectorService);
        QueryDTO dto = new QueryDTO();
        dto.setQuestion("什么时候开展本科教学工作诊断评估工作");
        QueryResponse response = service.query(1L, dto);

        assertEquals(1, response.getReferences().size());
        assertFalse(response.getReferences().get(0).contains("全体同学"));
        assertFalse(response.getReferences().get(0).contains("为进一步提升"));
        assertTrue(response.getReferences().get(0).contains("4月22日至25日开展本科教学工作诊断评估"));
    }

    private Chunk chunk(Long id, String content, float[] embedding) {
        Chunk chunk = new Chunk();
        chunk.setId(id);
        chunk.setDocumentId(1L);
        chunk.setUserId(1L);
        chunk.setContent(content);
        chunk.setEmbedding(VectorUtil.serialize(embedding));
        chunk.setChunkIndex(id.intValue());
        return chunk;
    }
}
