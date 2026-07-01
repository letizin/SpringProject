package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.domain.Channel;
import com.arca.domain.Post;
import com.arca.service.ChannelService;
import com.arca.service.CommentService;
import com.arca.service.PostService;
import com.arca.service.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class PostController {

    private final ChannelService channelService;
    private final PostService postService;
    private final CommentService commentService;
    private final VoteService voteService;

    /** 게시글 상세: /b/{code}/{postId} */
    @GetMapping("/b/{code}/{postId}")
    public String detail(@PathVariable String code,
                         @PathVariable Long postId,
                         @AuthenticationPrincipal CustomUserDetails me,
                         Model model) {
        Channel channel = channelService.getByCode(code);
        Post post = postService.getDetail(postId);   // 조회수 +1

        Long myId = (me != null) ? me.getId() : null;

        model.addAttribute("channel", channel);
        model.addAttribute("post", post);
        model.addAttribute("attachments", postService.getAttachments(postId));
        model.addAttribute("comments", commentService.getTree(postId));
        model.addAttribute("myVote", voteService.myPostVote(postId, myId));
        model.addAttribute("myId", myId);
        return "post/detail";
    }
}
