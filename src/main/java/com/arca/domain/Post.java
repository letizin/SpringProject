package com.arca.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.Data;

@Data
public class Post {
    private Long id;
    private Long channelId;
    private Long categoryId;
    private Long userId;
    private String title;
    private String content;
    private int viewCount;
    private int likeCount;
    private int dislikeCount;
    private int commentCount;
    private String isNotice;       // Y / N
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // join 결과용 (테이블 컬럼 아님)
    private String nickname;       // 작성자 닉네임
    private String categoryName;   // 말머리 이름
    private String channelCode;    // 채널 코드 (사용자 글 목록용)
    private String channelName;    // 채널 이름 (사용자 글 목록용)
    private int attachCount;       // 첨부파일 수
    private int contentImage;      // 본문 내 이미지 포함 여부 (1/0)

    /** 본문에 이미지가 들어있는가 */
    public boolean isHasImage() { return contentImage > 0; }
    /** 첨부파일이 있는가 */
    public boolean isHasFile() { return attachCount > 0; }

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yy-MM-dd");

    /** 목록 표시용 작성일: 24시간 이내면 HH:mm, 지나면 yy-MM-dd */
    public String getDisplayDate() {
        if (createdAt == null) return "";
        if (Duration.between(createdAt, LocalDateTime.now()).toHours() < 24) {
            return createdAt.format(TIME_FMT);
        }
        return createdAt.format(DATE_FMT);
    }
}
