package com.arca.domain;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserFace {
    private Long id;
    private Long userId;
    private String descriptor;   // 128차원 float JSON 배열 문자열
    private LocalDateTime createdAt;
}
