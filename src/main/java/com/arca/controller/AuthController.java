package com.arca.controller;

import com.arca.dto.SignupForm;
import com.arca.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    /** 닉네임 중복 확인 (AJAX) */
    @GetMapping("/check/nickname")
    @ResponseBody
    public Map<String, Boolean> checkNickname(@RequestParam String value) {
        boolean available = value != null && !value.isBlank() && !userService.isNicknameTaken(value.trim());
        return Map.of("available", available);
    }

    /** 아이디 중복 확인 (AJAX) */
    @GetMapping("/check/loginId")
    @ResponseBody
    public Map<String, Boolean> checkLoginId(@RequestParam String value) {
        boolean available = value != null && !value.isBlank() && !userService.isLoginIdTaken(value.trim());
        return Map.of("available", available);
    }

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("signupForm", new SignupForm());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute SignupForm signupForm,
                         BindingResult bindingResult) {
        if (userService.isLoginIdTaken(signupForm.getLoginId())) {
            bindingResult.rejectValue("loginId", "duplicate", "이미 사용 중인 아이디입니다");
        }
        if (userService.isNicknameTaken(signupForm.getNickname())) {
            bindingResult.rejectValue("nickname", "duplicate", "이미 사용 중인 닉네임입니다");
        }
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }
        userService.signup(signupForm);
        return "redirect:/login?signup";
    }
}
