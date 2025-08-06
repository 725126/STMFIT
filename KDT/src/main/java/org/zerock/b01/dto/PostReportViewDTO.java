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
public class PostReportViewDTO {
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
                .contentSummary(stripHtmlAndTruncate(post.getContent()))
                .writerName(post.getWriter().getUName())
                .writerProfileUrl(Optional.ofNullable(post.getWriter().getUrl())
                        .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png"))
                .formattedDate(formatDate(post.getRegDate()))
                .build();
    }

    private static String formatDate(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm");
        return dateTime.format(formatter);
    }

    private static String stripHtmlAndTruncate(String html) {
        String text = html.replaceAll("<[^>]*>", ""); // HTML 태그 제거
        return text.length() > 100 ? text.substring(0, 100) + "..." : text;
    }
}
