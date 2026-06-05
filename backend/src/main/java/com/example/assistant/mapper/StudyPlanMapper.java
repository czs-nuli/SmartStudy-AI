package com.example.assistant.mapper;

import com.example.assistant.entity.StudyPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudyPlanMapper {

    int insert(StudyPlan plan);

    List<StudyPlan> findByUserId(@Param("userId") Long userId);

    int countByUserId(@Param("userId") Long userId);

    int countActiveByUserId(@Param("userId") Long userId);

    int updateStatus(@Param("id") Long id, @Param("userId") Long userId, @Param("status") String status);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
