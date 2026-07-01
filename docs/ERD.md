# EndTestProject ERD

아카라이브 스타일 채널 게시판 - Oracle 스키마 ERD
(GitHub / VS Code Mermaid / https://mermaid.live 에서 렌더링 가능)

```mermaid
erDiagram
    USERS ||--o{ USER_FACES     : "얼굴등록"
    USERS ||--o{ CHANNELS       : "소유(owner)"
    USERS ||--o{ POSTS          : "작성"
    USERS ||--o{ COMMENTS       : "작성"
    USERS ||--o{ POST_VOTES     : "추천"
    USERS ||--o{ COMMENT_VOTES  : "추천"
    USERS ||--o{ CHANNEL_SUBS   : "구독"
    USERS ||--o{ POST_REPORTS   : "신고"

    CHANNELS ||--o{ CATEGORIES   : "말머리"
    CHANNELS ||--o{ POSTS        : "게시글"
    CHANNELS ||--o{ CHANNEL_SUBS : "구독자"

    CATEGORIES ||--o{ POSTS      : "분류(nullable)"

    POSTS ||--o{ COMMENTS     : "댓글"
    POSTS ||--o{ POST_VOTES   : "추천/비추천"
    POSTS ||--o{ ATTACHMENTS  : "첨부"
    POSTS ||--o{ POST_REPORTS : "신고"

    COMMENTS ||--o{ COMMENTS       : "대댓글(parent)"
    COMMENTS ||--o{ COMMENT_VOTES  : "추천"

    USERS {
        NUMBER      id PK
        VARCHAR2    login_id UK
        VARCHAR2    password
        VARCHAR2    nickname
        VARCHAR2    email
        VARCHAR2    role "USER/ADMIN"
        TIMESTAMP   created_at
    }
    USER_FACES {
        NUMBER      id PK
        NUMBER      user_id FK
        CLOB        descriptor "128차원 JSON"
        TIMESTAMP   created_at
    }
    CHANNELS {
        NUMBER      id PK
        VARCHAR2    code UK
        VARCHAR2    name
        VARCHAR2    description
        NUMBER      owner_id FK
        TIMESTAMP   created_at
    }
    CATEGORIES {
        NUMBER      id PK
        NUMBER      channel_id FK
        VARCHAR2    name
        NUMBER      sort_order
    }
    POSTS {
        NUMBER      id PK
        NUMBER      channel_id FK
        NUMBER      category_id FK "nullable"
        NUMBER      user_id FK
        VARCHAR2    title
        CLOB        content
        NUMBER      view_count
        NUMBER      like_count
        NUMBER      dislike_count
        NUMBER      comment_count
        CHAR        is_notice "Y/N"
        TIMESTAMP   created_at
        TIMESTAMP   updated_at
    }
    COMMENTS {
        NUMBER      id PK
        NUMBER      post_id FK
        NUMBER      user_id FK
        NUMBER      parent_id FK "nullable(자기참조)"
        VARCHAR2    content
        NUMBER      like_count
        TIMESTAMP   created_at
    }
    POST_VOTES {
        NUMBER      id PK
        NUMBER      post_id FK
        NUMBER      user_id FK
        NUMBER      vote_type "1/-1"
        TIMESTAMP   created_at
    }
    COMMENT_VOTES {
        NUMBER      id PK
        NUMBER      comment_id FK
        NUMBER      user_id FK
        NUMBER      vote_type "1"
        TIMESTAMP   created_at
    }
    ATTACHMENTS {
        NUMBER      id PK
        NUMBER      post_id FK
        VARCHAR2    orig_name
        VARCHAR2    saved_name
        VARCHAR2    file_path
        NUMBER      file_size
        TIMESTAMP   created_at
    }
    CHANNEL_SUBS {
        NUMBER      id PK
        NUMBER      channel_id FK
        NUMBER      user_id FK
        TIMESTAMP   created_at
    }
    POST_REPORTS {
        NUMBER      id PK
        NUMBER      post_id FK
        NUMBER      user_id FK
        VARCHAR2    reason
        TIMESTAMP   created_at
    }
```

## 관계 요약
- **USERS** : 모든 활동의 주체 (글/댓글/추천/구독/채널소유/얼굴등록)
- **CHANNELS** 1 : N **CATEGORIES**, **POSTS**
- **CATEGORIES** 1 : N **POSTS** (말머리는 선택 → nullable FK)
- **POSTS** 1 : N **COMMENTS**, **POST_VOTES**, **ATTACHMENTS**
- **COMMENTS** 자기참조(parent_id) → 무제한 대댓글
- **POST_VOTES / COMMENT_VOTES / POST_REPORTS** : (대상, user) UNIQUE → 1인 1표(1회)
