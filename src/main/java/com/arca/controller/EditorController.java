package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.domain.Attachment;
import com.arca.service.FileService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 위지윅 에디터 본문 내 인라인 이미지 업로드.
 * 저장 후 접근 URL을 반환하면 에디터가 그 자리에 <img>를 삽입한다.
 */
@RestController
@RequiredArgsConstructor
public class EditorController {

    private final FileService fileService;

    @PostMapping("/editor/image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file,
                                         @AuthenticationPrincipal CustomUserDetails me) {
        if (me == null) {
            return ResponseEntity.status(401).build();
        }
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Attachment att = fileService.save(file);
        return ResponseEntity.ok(Map.of("url", "/upload/" + att.getSavedName()));
    }
}
