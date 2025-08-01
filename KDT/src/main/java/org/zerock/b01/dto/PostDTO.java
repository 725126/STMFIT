package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Category;
import org.zerock.b01.domain.Game;
import org.zerock.b01.domain.Post;
import org.zerock.b01.domain.UserBy;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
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
    private LocalDateTime modDate;
    private int viewCount; // 조회수
    private int commentCount;
    private String timeAgo;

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
