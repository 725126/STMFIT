package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.zerock.b01.dto.PostDTO;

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

    private int commentCount; // 댓글 수

    private int viewCount; // 조회수

    private boolean isPinned;      // 고정 여부
    private boolean isImportant;   // 필독 여부

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostImage> images;

    public void edit(PostDTO postDTO) {
        this.title = postDTO.getTitle();
        this.content = postDTO.getContent();
        this.category = postDTO.getCategory();
        this.thumbnailUrl = postDTO.getThumbnailUrl();
    }

    public void increaseViewCount() {
        this.viewCount++;
    }
}
