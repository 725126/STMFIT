package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentDTO {
    private Long commentId;
    private Long postId;
    private String userId;
    private String content;
    private String nickname;
    private String profileUrl;
    private int recommendCount;
    private String date;
}
