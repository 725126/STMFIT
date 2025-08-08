package org.zerock.b01.dto;

import lombok.*;
import org.zerock.b01.domain.Post;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class PostReportViewDTO { // 게시글 신고 페이지(write) 용 DTO
    private Long pid;
    private String title;
    private String contentSummary;
    private String writerName;
    private String writerProfileUrl;
    private String formattedDate;

    public static PostReportViewDTO from(Post post) {
        return PostReportViewDTO.builder()
                .pid(post.getPid())
                .title(post.getTitle())
                .contentSummary(PostReportDTO.stripHtmlAndTruncate(post.getContent()))
                .writerName(post.getWriter().getUName())
                .writerProfileUrl(Optional.ofNullable(post.getWriter().getUrl())
                        .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png"))
                .formattedDate(PostReportDTO.formatDate(post.getRegDate()))
                .build();
    }
}
