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
    private Long cId;

    private String name;                  // 커뮤니티 이름
    private String url;                   // 커뮤니티 URL

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_appid")
    private Game game;                   // 연동된 스팀 게임

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_uid")
    private UserBy creator;              // 커뮤니티 만든 유저 (커뮤니티 운영자(매니저/부매니저)가 아님)

    private boolean discordLinked;       // 디스코드 초대링크 연동 여부

    @Column(nullable = true)
    private String inviteUrl; // 디스코드 초대 링크

    @Builder.Default
    private Long favorites = 0L;

    private boolean blocked;

    public void SetBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public void addFavorite() {
        if (favorites == null) favorites = 0L;
        favorites++;
    }

    public void minusFavorite() {
        if (favorites == null || favorites == 0L) return;
        favorites--;
    }

    public void changeName(String newName) {
        this.name = newName;
    }

    public void changeInviteUrl(String newUrl) {
        this.inviteUrl = newUrl;
    }

    public void changeDiscordLinked(boolean newDiscordLinked) {
        this.discordLinked = newDiscordLinked;
    }
}
