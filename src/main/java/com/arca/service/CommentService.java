package com.arca.service;

import com.arca.domain.Comment;
import com.arca.mapper.CommentMapper;
import com.arca.mapper.CommentVoteMapper;
import com.arca.mapper.PostMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final CommentVoteMapper commentVoteMapper;
    private final PostMapper postMapper;

    /** 게시글의 댓글을 트리(최상위 + 대댓글) 구조로 반환 */
    public List<Comment> getTree(Long postId) {
        List<Comment> all = commentMapper.findByPostId(postId);

        Map<Long, Comment> byId = new LinkedHashMap<>();
        for (Comment c : all) {
            byId.put(c.getId(), c);
        }
        List<Comment> roots = new ArrayList<>();
        for (Comment c : all) {
            if (c.getParentId() == null) {
                roots.add(c);
            } else {
                Comment parent = byId.get(c.getParentId());
                if (parent != null) {
                    parent.getChildren().add(c);
                } else {
                    roots.add(c); // 부모가 없으면 최상위로 취급
                }
            }
        }
        return roots;
    }

    @Transactional
    public Long add(Long postId, Long userId, Long parentId, String content) {
        Comment c = new Comment();
        c.setPostId(postId);
        c.setUserId(userId);
        c.setParentId(parentId);
        c.setContent(content);
        commentMapper.insert(c);
        postMapper.recalcCommentCount(postId);
        return c.getId();
    }

    public Comment get(Long id) {
        return commentMapper.findById(id);
    }

    /** 댓글 + 모든 하위 답글 삭제 (관련 추천도 함께 정리) */
    @Transactional
    public void delete(Long id, Long postId) {
        List<Long> ids = commentMapper.findDescendantIds(id); // 깊은 것부터
        for (Long cid : ids) {
            commentVoteMapper.deleteByComment(cid);  // 추천 먼저(FK)
            commentMapper.deleteOne(cid);            // 깊은 답글부터 삭제(self-FK)
        }
        postMapper.recalcCommentCount(postId);
    }
}
