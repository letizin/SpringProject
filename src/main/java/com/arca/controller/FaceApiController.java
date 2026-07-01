package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.domain.User;
import com.arca.dto.FaceRequest;
import com.arca.mapper.UserMapper;
import com.arca.service.FaceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 안면인식 간편 로그인 REST API.
 *  - /face/register : 로그인 상태에서 본인 얼굴 등록
 *  - /face/login    : 얼굴로 로그인(세션에 인증 저장)
 */
@RestController
@RequiredArgsConstructor
public class FaceApiController {

    private final FaceService faceService;
    private final UserMapper userMapper;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    @PostMapping("/face/register")
    public ResponseEntity<?> register(@RequestBody FaceRequest req,
                                      @AuthenticationPrincipal CustomUserDetails me) {
        if (me == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "msg", "로그인이 필요합니다."));
        }
        faceService.register(me.getId(), req.getDescriptor());
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping("/face/login")
    public ResponseEntity<?> login(@RequestBody FaceRequest req,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        Long userId = faceService.match(req.getDescriptor());
        if (userId == null) {
            return ResponseEntity.ok(Map.of("matched", false));
        }

        User user = userMapper.findById(userId);
        CustomUserDetails ud = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());

        // SecurityContext 생성 후 세션에 저장 → 이후 요청부터 로그인 상태 유지
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return ResponseEntity.ok(Map.of(
                "matched", true,
                "nickname", user.getNickname(),
                "redirect", "/"));
    }
}
