package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Post;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentDTO {
    private Long commentId;
    private Long postId;
    private String userId;
    private Post post;
    private PostDTO postDTO;
    private String content;
    private String nickname;
    private String profileUrl;
    private int recommendCount;
    private String date;
    private String timeAgo;
}
