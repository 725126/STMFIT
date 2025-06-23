package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Favorite extends BaseEntity { // 즐겨찾기
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uid")
    private UserBy user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_cid")
    private Community community;
}
