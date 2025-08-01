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
public class Category extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caId;

    private String caName; // 카테고리명

    private int sortOrder; // 정렬 순서

    private boolean operatorOnly; // 구:managerOnly, true이면  커뮤니티 관리자(매니저/부매니저)만 글쓰기 가능

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    private Community community;

    public void changeName(String newName) {
        this.caName = newName;
    }

    public void changeSortOrder(int order) {
        this.sortOrder = order;
    }

    public void changeOperatorOnly(boolean operatorOnly) {
        this.operatorOnly = operatorOnly;
    }
}
