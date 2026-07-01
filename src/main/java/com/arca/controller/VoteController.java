package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.service.VoteService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 추천/비추천 AJAX 엔드포인트. JSON 반환.
 */
@RestController
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    /** 게시글 추천(type=1)/비추천(type=-1) */
    @PostMapping("/posts/{postId}/vote")
    public ResponseEntity<Map<String, Object>> votePost(
            @PathVariable Long postId,
            @RequestParam int type,
            @AuthenticationPrincipal CustomUserDetails me) {
        if (me == null) {
            return ResponseEntity.status(401).build();
        }
        if (type != 1 && type != -1) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(voteService.votePost(postId, me.getId(), type));
    }

    /** 댓글 추천 토글 */
    @PostMapping("/comments/{commentId}/like")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> likeComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal CustomUserDetails me) {
        if (me == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(voteService.likeComment(commentId, me.getId()));
    }
}
