package org.zerock.b01.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.UserBy;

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

    public CommunityDTO(Community community) {
        this.cId = community.getCId();
        this.name = community.getName();
        this.url = community.getUrl();
        this.game = community.getGame();
        this.discordLinked = community.isDiscordLinked();
        this.inviteUrl = community.getInviteUrl();
        this.favorites = community.getFavorites();

        if (community.getGame() != null) {
            this.gameDTO = new GameDTO(community.getGame()); // <-- Community 엔티티를 CommunityDTO로 변환해서 할당!
        } else {
            this.gameDTO = null; // 커뮤니티가 없는 경우 null
        }
    }
}
