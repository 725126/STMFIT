package org.zerock.b01.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Community extends BaseEntity { // 커뮤니티
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;                  // 커뮤니티 이름
    private String url;                   // 커뮤니티 URL

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_appid")
    private Game game;                   // 연동된 스팀 게임

    private boolean discordLinked;       // 디스코드 연동 여부

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_uid")
    private UserBy creator;              // 커뮤니티 만든 유저

    @Column(nullable = true)
    private String inviteUrl; // 디스코드 초대 링크

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "community_user_favorite",
            joinColumns = @JoinColumn(name = "community_id"),
            inverseJoinColumns = @JoinColumn(name = "favorite_id")
    )
    private Set<Favorite> favorites = new HashSet<>();
}
