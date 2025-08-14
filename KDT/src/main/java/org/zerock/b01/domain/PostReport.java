package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "post_report", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"post_id", "user_id"})
})
public class PostReport extends BaseEntity{ // 게시글 신고

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prId; // 게시글 신고 ID (기본키)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post; // 신고 대상 게시글

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserBy reporter; // 신고자

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReportReason reason; // 신고 사유

    @Column(length = 500)
    private String description; // 신고자의 설명

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ReportStatus status = ReportStatus.PENDING; // 처리 상태 (예: PENDING, DELETED, REJECTED, HIDDEN)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_uid")
    private UserBy admin; // 해당 신고를 처리한 관리자

    @Column(length = 1000)
    private String adminMemo; // 처리 사유 또는 판단 근거 메모


    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public void setAdminMemo(String memo) {
        this.adminMemo = memo;
    }

    public void setAdmin(UserBy admin) {
        this.admin = admin;
    }

}
