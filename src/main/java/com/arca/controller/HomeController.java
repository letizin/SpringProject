package com.arca.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // 메인 채널로 이동
        return "redirect:/b/maplestory";
    }
}
