package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.domain.Channel;
import com.arca.domain.Post;
import com.arca.mapper.CommentMapper;
import com.arca.mapper.PostMapper;
import com.arca.mapper.UserMapper;
import com.arca.service.ChannelService;
import com.arca.service.PostService;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 관리자 페이지 (ROLE_ADMIN 전용).
 */
@Controller
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final ChannelService channelService;
    private final PostService postService;
    private final com.arca.service.ReportService reportService;

    /** 관리자 대시보드 */
    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userMapper.countAll());
        model.addAttribute("channelCount", channelService.getAll().size());
        model.addAttribute("postCount", postMapper.countAll());
        model.addAttribute("commentCount", commentMapper.countAll());
        model.addAttribute("users", userMapper.findAll());
        model.addAttribute("recentPosts", postMapper.findRecent(10));

        // 채널 + 채널별 말머리
        java.util.List<Channel> channels = channelService.getAll();
        Map<Long, Object> catMap = new LinkedHashMap<>();
        for (Channel ch : channels) {
            catMap.put(ch.getId(), channelService.getCategories(ch.getId()));
        }
        model.addAttribute("channels", channels);
        model.addAttribute("categoriesByChannel", catMap);
        model.addAttribute("reports", reportService.getAll());
        model.addAttribute("reportCount", reportService.countAll());
        return "admin/dashboard";
    }

    /** 신고 무시(삭제) */
    @PostMapping("/admin/reports/{id}/dismiss")
    public String dismissReport(@PathVariable Long id) {
        reportService.dismiss(id);
        return "redirect:/admin";
    }

    /** 채널 추가 (기본 말머리 포함) */
    @PostMapping("/admin/channels")
    public String addChannel(@RequestParam String code,
                             @RequestParam String name,
                             @RequestParam(required = false) String description,
                             @AuthenticationPrincipal CustomUserDetails me) {
        if (code != null && !code.isBlank() && name != null && !name.isBlank()) {
            channelService.createChannel(code.trim(), name.trim(), description, me.getId());
        }
        return "redirect:/admin";
    }

    /** 말머리 추가 */
    @PostMapping("/admin/channels/{channelId}/categories")
    public String addCategory(@PathVariable Long channelId, @RequestParam String name) {
        if (name != null && !name.isBlank()) {
            channelService.addCategory(channelId, name.trim());
        }
        return "redirect:/admin";
    }

    /** 말머리 삭제 */
    @PostMapping("/admin/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id) {
        channelService.deleteCategory(id);
        return "redirect:/admin";
    }

    /** 게시글 공지 지정/해제 토글 */
    @PostMapping("/admin/posts/{id}/notice")
    public String toggleNotice(@PathVariable Long id) {
        Post p = postService.get(id);
        if (p != null) {
            postService.setNotice(id, !"Y".equals(p.getIsNotice()));
        }
        return "redirect:/admin";
    }

    /** 회원 권한 변경 (USER <-> ADMIN) */
    @PostMapping("/admin/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam String role,
                             @AuthenticationPrincipal CustomUserDetails me) {
        // 본인 권한은 변경 불가 (관리자 잠금 방지)
        if (!me.getId().equals(id) && ("USER".equals(role) || "ADMIN".equals(role))) {
            userMapper.updateRole(id, role);
        }
        return "redirect:/admin";
    }

    /** 게시글 강제 삭제 */
    @PostMapping("/admin/posts/{id}/delete")
    public String deletePost(@PathVariable Long id) {
        postService.delete(id);
        return "redirect:/admin";
    }
}
