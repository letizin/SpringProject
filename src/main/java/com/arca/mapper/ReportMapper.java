package com.arca.mapper;

import com.arca.domain.PostReport;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReportMapper {
    int insert(PostReport report);
    int existsByPostAndUser(@Param("postId") Long postId, @Param("userId") Long userId);
    List<PostReport> findAllWithInfo();
    int countAll();
    int deleteById(@Param("id") Long id);
    int deleteByPostId(@Param("postId") Long postId);
}
