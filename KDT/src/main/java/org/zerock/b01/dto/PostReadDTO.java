package org.zerock.b01.dto;

import jakarta.persistence.Column;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
public class PostReadDTO {
    Long pid;

    String title;
    String contentHtml;   // 에디터 원본이 필요하면 유지
    String contentText;   // 목록/미리보기용 (태그 제거)
    String createdDate;   // "yyyy.MM.dd. HH:mm" 포맷
    long viewCount;
    private boolean pinned;      // 고정 여부
    private boolean important;   // 필독 여부
    private boolean modified; // 수정 여부

    // 작성자
    String writerId;
    String writerName;
    String writerProfileUrl;

    // 카테고리/커뮤니티/게임
    Long caId;
    String categoryName;
    String categoryColorHex;
    Long cId;
    String communityName;
    String appid;
    String gameTitle;

    // 뷰 표시 플래그(권한/내 글 여부 등 필요하면 확장)
    Boolean mine;
    Boolean managerOrSub;
}
