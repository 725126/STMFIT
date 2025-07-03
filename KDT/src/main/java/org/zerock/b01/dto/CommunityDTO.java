package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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
    private Game game;
    private String appid;
    private UserBy creator;
    private boolean discordLinked;
    private String inviteUrl;
    private Long favorites;
    private Long posts;
}
