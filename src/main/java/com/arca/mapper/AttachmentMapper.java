package com.arca.mapper;

import com.arca.domain.Attachment;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AttachmentMapper {
    int insert(Attachment attachment);
    List<Attachment> findByPostId(@Param("postId") Long postId);
    int delete(@Param("id") Long id);
    int deleteByPostId(@Param("postId") Long postId);
}
