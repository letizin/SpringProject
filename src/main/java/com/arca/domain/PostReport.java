package com.arca.domain;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class PostReport {
    private Long id;
    private Long postId;
    private Long userId;
    private String reason;
    private LocalDateTime createdAt;

    // join 결과용 (관리자 목록)
    private String reporterNickname;
    private String postTitle;
    private String channelCode;
    private String channelName;
}
