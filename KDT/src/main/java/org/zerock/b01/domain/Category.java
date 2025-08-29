package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caId;

    private String caName; // 카테고리명

    private int sortOrder; // 정렬 순서

    private boolean operatorOnly; // 구:managerOnly, true이면  커뮤니티 관리자(매니저/부매니저)만 글쓰기 가능

    @Column
    private LocalDateTime deleteDueAt; // 물리 삭제 예정 시각

    @Column
    private LocalDateTime restoreDueAt; // 복원 예정 시각

    @Column(length = 7) // "#ffffff"
    private String colorHex; // 카테고리 색상

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    private Community community;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16, columnDefinition = "VARCHAR(16) DEFAULT 'PUBLIC'")
    private Visibility visibility = Visibility.PUBLIC; // 카테고리 공개 여부 (관리자 기능)

    public void setRestoreDueAtPlus7Days() {
        this.restoreDueAt = LocalDateTime.now().plusDays(7);
    }

    public void cleanDeleteDueAt() {
        this.deleteDueAt = null;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public void changeName(String newName) {
        this.caName = newName;
    }

    public void changeSortOrder(int order) {
        this.sortOrder = order;
    }

    public void changeOperatorOnly(boolean operatorOnly) {
        this.operatorOnly = operatorOnly;
    }

    public void setVisibility(Visibility visibility) {
        this.visibility = visibility;
    }
}
