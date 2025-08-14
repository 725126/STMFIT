package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.zerock.b01.dto.CommentDTO;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment extends BaseEntity { // 댓글
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long coId;

    @Lob
    private String content; // 댓글 내용 (이모티콘 허용 → HTML or Quill delta 저장 가능)

    private boolean hidden; // 숨김 여부 (관리자 기능용)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserBy user;

    @Column(nullable = false)
    private int recommendCount;

    public void edit(String content) {
        this.content = content;
    }

    public void increaseRecommend() {
        this.recommendCount++;
    }

    public void decreaseRecommend() {
        if(this.recommendCount > 0) this.recommendCount--;
    }
}
