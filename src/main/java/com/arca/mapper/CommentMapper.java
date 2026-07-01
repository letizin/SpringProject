package com.arca.mapper;

import com.arca.domain.Comment;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommentMapper {
    List<Comment> findByPostId(@Param("postId") Long postId);
    Comment findById(@Param("id") Long id);
    int insert(Comment comment);

    /** 해당 댓글과 모든 하위 답글 id (가장 깊은 것부터) */
    List<Long> findDescendantIds(@Param("id") Long id);
    int deleteOne(@Param("id") Long id);
    /** 게시글의 모든 댓글 id, 가장 깊은 답글부터 */
    List<Long> findIdsByPostId(@Param("postId") Long postId);

    int increaseLike(@Param("id") Long id, @Param("delta") int delta);
    int countAll();
}
