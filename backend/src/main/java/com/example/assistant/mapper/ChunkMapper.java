package com.example.assistant.mapper;

import com.example.assistant.entity.Chunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChunkMapper {

    int insertBatch(@Param("chunks") List<Chunk> chunks);

    List<Chunk> findByUserId(@Param("userId") Long userId);

    List<Chunk> findAllWithEmbedding();

    List<Chunk> findByIds(@Param("ids") List<Long> ids, @Param("userId") Long userId);

    int countByUserId(@Param("userId") Long userId);

    List<Chunk> findByDocumentIdAndUserId(@Param("documentId") Long documentId, @Param("userId") Long userId);

    int deleteByDocumentIdAndUserId(@Param("documentId") Long documentId, @Param("userId") Long userId);

    int updateEmbedding(@Param("id") Long id, @Param("embedding") String embedding);
}
