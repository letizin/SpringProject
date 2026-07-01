package com.arca.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostVoteMapper {
    /** 사용자의 현재 투표값(1/-1), 없으면 null */
    Integer findVoteType(@Param("postId") Long postId, @Param("userId") Long userId);

    int insertVote(@Param("postId") Long postId, @Param("userId") Long userId,
                   @Param("voteType") int voteType);
    int updateVote(@Param("postId") Long postId, @Param("userId") Long userId,
                   @Param("voteType") int voteType);
    int deleteVote(@Param("postId") Long postId, @Param("userId") Long userId);
    int deleteByPostId(@Param("postId") Long postId);

    /** post_votes 집계로 posts.like_count / dislike_count 재계산 */
    int recalcCounts(@Param("postId") Long postId);
}
