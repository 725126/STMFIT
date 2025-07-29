package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Category;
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
    private LocalDateTime modDate;
    private int viewCount; // 조회수
    private int commentCount;
    private String timeAgo;
}
