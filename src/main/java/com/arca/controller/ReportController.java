package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.service.ReportService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 게시글 신고 (AJAX). 로그인 사용자 1인 1회.
 */
@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/posts/{postId}/report")
    public ResponseEntity<?> report(@PathVariable Long postId,
                                    @RequestParam(required = false) String reason,
                                    @AuthenticationPrincipal CustomUserDetails me) {
        if (me == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "msg", "로그인이 필요합니다."));
        }
        boolean ok = reportService.report(postId, me.getId(), reason);
        if (!ok) {
            return ResponseEntity.ok(Map.of("ok", false, "msg", "이미 신고한 게시글입니다."));
        }
        return ResponseEntity.ok(Map.of("ok", true, "msg", "신고가 접수되었습니다."));
    }
}
