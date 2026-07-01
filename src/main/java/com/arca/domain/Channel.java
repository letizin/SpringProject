package com.arca.domain;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Channel {
    private Long id;
    private String code;
    private String name;
    private String description;
    private Long ownerId;
    private LocalDateTime createdAt;
}
