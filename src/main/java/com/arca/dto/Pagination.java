package com.arca.dto;

import lombok.Getter;

/**
 * 페이지네이션 계산 (1-base, 10개 단위 블록)
 */
@Getter
public class Pagination {
    private final int page;        // 현재 페이지
    private final int size;        // 페이지당 글 수
    private final int total;       // 전체 글 수
    private final int totalPages;  // 전체 페이지 수
    private final int blockSize = 10;
    private final int startPage;
    private final int endPage;
    private final boolean hasPrev;
    private final boolean hasNext;

    public Pagination(int page, int size, int total) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = Math.max(1, (int) Math.ceil((double) total / size));

        int currentBlock = (int) Math.ceil((double) page / blockSize);
        this.startPage = (currentBlock - 1) * blockSize + 1;
        this.endPage = Math.min(startPage + blockSize - 1, totalPages);
        this.hasPrev = startPage > 1;
        this.hasNext = endPage < totalPages;
    }
}
