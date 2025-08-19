package org.zerock.b01.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.service.TimeService;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommunityDTO {
    private Long cId;
    private String name;
    private String url;
    @JsonIgnore
    private Game game;
    private String appid;
    private UserBy creator;
    private boolean discordLinked;
    private String inviteUrl;
    private Long favorites;
    private Long posts;
    private GameDTO gameDTO;
    private String gameName;
    private String creatorName;
    private String managerName;
    private boolean blocked;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime regDate;

    private String timeAgo;

    public CommunityDTO(Community community) {
        this.cId = community.getCId();
        this.name = community.getName();
        this.url = community.getUrl();
        this.creator = community.getCreator();
        this.game = community.getGame();
        this.gameName = community.getGame().getName();
        this.creatorName = community.getCreator().getUName();
        this.appid = community.getGame().getAppid();
        this.discordLinked = community.isDiscordLinked();
        this.inviteUrl = community.getInviteUrl();
        this.favorites = community.getFavorites();
        this.regDate = community.getRegDate();
        this.blocked = community.isBlocked();

        if (community.getGame() != null) {
            this.gameDTO = new GameDTO(community.getGame()); // <-- Community 엔티티를 CommunityDTO로 변환해서 할당!
            this.appid = this.gameDTO.getAppid();
        } else {
            this.gameDTO = null; // 커뮤니티가 없는 경우 null
        }
    }

    public static CommunityDTO fromEntity(Community community) {
        if (community == null) {
            return null;
        }

        CommunityDTO communityDTO = CommunityDTO.builder()
                .cId(community.getCId())
                .name(community.getName())
                .gameName(community.getGame().getName())
                .creatorName(community.getCreator().getUName())
                .appid(community.getGame().getAppid())
                .url(community.getUrl())
                .creator(community.getCreator())
                .discordLinked(community.isDiscordLinked())
                .inviteUrl(community.getInviteUrl())
                .favorites(community.getFavorites())
                .blocked(community.isBlocked())
                .regDate(community.getRegDate())
                .timeAgo(TimeService.calculateTimeAgo(community.getRegDate()))
                .build();

        // Game 엔티티가 존재하면 GameDTO로 변환하여 할당
        if (community.getGame() != null) {
            communityDTO.setGameDTO(GameDTO.fromEntity(community.getGame())); // GameDTO에도 fromEntity 추가 필요
            communityDTO.setAppid(communityDTO.getGameDTO().getAppid());
        }

        return communityDTO;
    }

}
