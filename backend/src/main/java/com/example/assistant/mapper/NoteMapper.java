package com.example.assistant.mapper;

import com.example.assistant.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoteMapper {

    int insert(Note note);

    int update(Note note);

    List<Note> findByUserId(@Param("userId") Long userId);

    List<Note> search(@Param("userId") Long userId, @Param("keyword") String keyword);

    int countByUserId(@Param("userId") Long userId);

    Note findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
