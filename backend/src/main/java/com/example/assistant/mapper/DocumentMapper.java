package com.example.assistant.mapper;

import com.example.assistant.entity.Document;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DocumentMapper {

    int insert(Document document);

    Document findById(@Param("id") Long id);

    List<Document> findByUserId(@Param("userId") Long userId);

    List<Document> search(@Param("userId") Long userId, @Param("keyword") String keyword);

    int countByUserId(@Param("userId") Long userId);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
