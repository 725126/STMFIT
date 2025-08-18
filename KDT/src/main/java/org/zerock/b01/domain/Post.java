package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.zerock.b01.dto.PostDTO;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Post extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pid;

    @ManyToOne(fetch = FetchType.LAZY)
    private UserBy writer;

    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    private String title; // 제목

    @Lob
    private String content; // 내용

    private String thumbnailUrl; // 썸네일 이미지 URL

    @Builder.Default
    private int commentCount = 0;   // 댓글 수

    @Builder.Default
    private int likesCount = 0;   // 좋아요 수

    @Builder.Default // Lombok 빌더 기본값 유지
    private long viewCount = 0; // 조회수

    @Column(name = "is_pinned")
    private boolean pinned;      // 고정 여부

    @Column(name = "is_important")
    private boolean important;   // 필독 여부

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16, columnDefinition = "VARCHAR(16) DEFAULT 'PUBLIC'")
    private Visibility visibility = Visibility.PUBLIC; // 게시글 공개 여부 (관리자 기능)

    @Column
    private LocalDateTime deleteDueAt; // 물리 삭제 예정 시각

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostImage> images;

    public void edit(PostDTO postDTO) {
        this.title = postDTO.getTitle();
        this.content = postDTO.getContent();
        this.category = postDTO.getCategory();
        this.thumbnailUrl = postDTO.getThumbnailUrl();
    }

    public void setDeleteDueAtPlus30Days() {
        this.deleteDueAt = LocalDateTime.now().plusDays(30);
    }

    public void incrementCommentCount() {
        this.commentCount++;
    }

    public void decrementCommentCount() {
        if (this.commentCount > 0) this.commentCount--;
    }

    public void incrementLikesCount() {
        this.likesCount++;
    }

    public void decrementLikesCount() {
        if (this.likesCount > 0) this.likesCount--;
    }

    public void setVisibility(Visibility visibility) {
        this.visibility = visibility;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public void setImportant(boolean important) {
        this.important = important;
    }

    public void setDeleteDueAt(LocalDateTime deleteDueAt) {
        this.deleteDueAt = deleteDueAt;
    }

    public void clearDeleteDueAtIfAny() {
        this.deleteDueAt = null;
    }
}
