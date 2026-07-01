package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.domain.Comment;
import com.arca.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /** 댓글/대댓글 작성 */
    @PostMapping("/comments")
    public String add(@RequestParam Long postId,
                      @RequestParam String channelCode,
                      @RequestParam(required = false) Long parentId,
                      @RequestParam String content,
                      @AuthenticationPrincipal CustomUserDetails me) {
        if (content != null && !content.isBlank()) {
            commentService.add(postId, me.getId(), parentId, content.trim());
        }
        return "redirect:/b/" + channelCode + "/" + postId;
    }

    /** 댓글 삭제 (본인 또는 관리자) */
    @PostMapping("/comments/{id}/delete")
    public String delete(@PathVariable Long id,
                         @RequestParam Long postId,
                         @RequestParam String channelCode,
                         @AuthenticationPrincipal CustomUserDetails me) {
        Comment c = commentService.get(id);
        if (c != null && (c.getUserId().equals(me.getId())
                || me.getUser().getRole().equals("ADMIN"))) {
            commentService.delete(id, postId);
        }
        return "redirect:/b/" + channelCode + "/" + postId;
    }
}
