package com.arca.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class Comment {
    private Long id;
    private Long postId;
    private Long userId;
    private Long parentId;        // null이면 최상위 댓글, 값이 있으면 대댓글
    private String content;
    private int likeCount;
    private LocalDateTime createdAt;

    // join 결과용
    private String nickname;      // 작성자 닉네임

    // 대댓글 목록 (서비스에서 트리로 조립)
    private List<Comment> children = new ArrayList<>();
}
