package com.arca.dto;

import lombok.Data;

/**
 * 게시글 목록 검색/정렬/페이징 조건
 */
@Data
public class PostSearch {
    private Long channelId;
    private Long categoryId;           // 말머리 필터 (null=전체)
    private String sort = "recent";    // recent | best (개념글) | popular
    private String searchType;         // title | titleContent | nickname
    private String keyword;

    private int page = 1;              // 1-base
    private int size = 20;             // 페이지당 글 수

    public int getOffset() {
        return (page - 1) * size;
    }
}
