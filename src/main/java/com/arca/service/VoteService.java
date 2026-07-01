package com.arca.service;

import com.arca.domain.Post;
import com.arca.mapper.CommentVoteMapper;
import com.arca.mapper.PostMapper;
import com.arca.mapper.PostVoteMapper;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final PostVoteMapper postVoteMapper;
    private final CommentVoteMapper commentVoteMapper;
    private final PostMapper postMapper;

    /**
     * 게시글 추천/비추천 토글.
     * voteType: 1=추천, -1=비추천
     * 같은 값 다시 누르면 취소, 반대 값 누르면 변경.
     * @return likeCount, dislikeCount, myVote(현재 내 투표상태: 1/-1/0)
     */
    @Transactional
    public Map<String, Object> votePost(Long postId, Long userId, int voteType) {
        Integer current = postVoteMapper.findVoteType(postId, userId);
        int myVote;
        if (current == null) {
            postVoteMapper.insertVote(postId, userId, voteType);
            myVote = voteType;
        } else if (current == voteType) {
            postVoteMapper.deleteVote(postId, userId);   // 토글 취소
            myVote = 0;
        } else {
            postVoteMapper.updateVote(postId, userId, voteType);
            myVote = voteType;
        }
        postVoteMapper.recalcCounts(postId);

        Post p = postMapper.findById(postId);
        Map<String, Object> result = new HashMap<>();
        result.put("likeCount", p.getLikeCount());
        result.put("dislikeCount", p.getDislikeCount());
        result.put("myVote", myVote);
        return result;
    }

    /** 댓글 추천 토글 (추천만, 1=추천) */
    @Transactional
    public Map<String, Object> likeComment(Long commentId, Long userId) {
        Integer current = commentVoteMapper.findVoteType(commentId, userId);
        int myVote;
        if (current == null) {
            commentVoteMapper.insertVote(commentId, userId, 1);
            myVote = 1;
        } else {
            commentVoteMapper.deleteVote(commentId, userId);
            myVote = 0;
        }
        commentVoteMapper.recalcLike(commentId);

        Map<String, Object> result = new HashMap<>();
        result.put("myVote", myVote);
        return result;
    }

    /** 현재 사용자의 게시글 투표 상태(1/-1/0) */
    public int myPostVote(Long postId, Long userId) {
        if (userId == null) return 0;
        Integer v = postVoteMapper.findVoteType(postId, userId);
        return v == null ? 0 : v;
    }
}
