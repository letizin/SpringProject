package com.arca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class PostForm {
    private Long id;                 // 수정 시 사용

    @NotBlank(message = "제목을 입력하세요")
    @Size(max = 300, message = "제목이 너무 깁니다")
    private String title;

    private Long categoryId;         // 말머리 (선택)
    private String content;
    private boolean notice;          // 공지 (관리자만)

    private List<MultipartFile> files;
}
