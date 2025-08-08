package org.zerock.b01.dto;

import lombok.*;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.UserBy;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class PostDTO {
    private Long pId;
    private Long caId;
    private String title;
    private String content;
    private UserBy writer;
    private Category category;
    private CommunityDTO communityDTO;
    private GameDTO gameDTO;
    private String thumbnailUrl; // 썸네일 이미지 URL
    private String gameUrl;
    private String gameName;
    private LocalDateTime regDate;
    private LocalDateTime modDate;
    private long viewCount; // 조회수
    private int commentCount;
    private String timeAgo;
    private boolean pinned;      // 고정 여부
    private boolean important;   // 필독 여부

    public PostDTO(Post post) {
        this.pId = post.getPid();
        this.title = post.getTitle();
        this.content = post.getContent();
        this.thumbnailUrl = post.getThumbnailUrl();
        this.viewCount = post.getViewCount();
        this.commentCount = post.getCommentCount();
        Game game = post.getCategory().getCommunity().getGame();
        this.gameUrl = game.getThumbnailUrl();
        this.gameName = game.getName();
    }
}
