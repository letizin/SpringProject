package com.arca.domain;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class User {
    private Long id;
    private String loginId;
    private String password;
    private String nickname;
    private String email;
    private String role;          // USER / ADMIN
    private LocalDateTime createdAt;
}
