package com.arca.controller;

import com.arca.domain.User;
import com.arca.mapper.UserMapper;
import com.arca.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;
    private final PostService postService;

    /** 특정 사용자가 작성한 글 목록: /users/{userId} */
    @GetMapping("/users/{userId}")
    public String userPosts(@PathVariable Long userId,
                            @RequestParam(defaultValue = "1") int page,
                            Model model) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return "redirect:/";
        }
        int size = 20;
        model.addAttribute("targetUser", user);
        model.addAttribute("posts", postService.getUserPosts(userId, page, size));
        model.addAttribute("pagination", postService.getUserPostsPagination(userId, page, size));
        return "user/posts";
    }
}
