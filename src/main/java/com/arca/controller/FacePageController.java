package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.service.FaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class FacePageController {

    private final FaceService faceService;

    /** 얼굴 등록 페이지 (로그인 필요) */
    @GetMapping("/face/setup")
    public String setup(@AuthenticationPrincipal CustomUserDetails me, Model model) {
        if (me == null) return "redirect:/login";
        model.addAttribute("hasFace", faceService.hasFace(me.getId()));
        return "face/setup";
    }
}
