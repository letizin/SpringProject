package com.arca.domain;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Attachment {
    private Long id;
    private Long postId;
    private String origName;     // 업로드 원본 파일명
    private String savedName;    // 저장된 파일명 (UUID)
    private String filePath;     // 실제 저장 절대경로
    private Long fileSize;
    private LocalDateTime createdAt;
}
