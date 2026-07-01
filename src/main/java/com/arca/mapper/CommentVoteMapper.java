package com.arca.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommentVoteMapper {
    Integer findVoteType(@Param("commentId") Long commentId, @Param("userId") Long userId);
    int insertVote(@Param("commentId") Long commentId, @Param("userId") Long userId,
                   @Param("voteType") int voteType);
    int deleteVote(@Param("commentId") Long commentId, @Param("userId") Long userId);
    int deleteByComment(@Param("commentId") Long commentId);
    int recalcLike(@Param("commentId") Long commentId);
}
