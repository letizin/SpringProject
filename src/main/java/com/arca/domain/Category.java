package com.arca.domain;

import lombok.Data;

@Data
public class Category {
    private Long id;
    private Long channelId;
    private String name;
    private Integer sortOrder;
}
