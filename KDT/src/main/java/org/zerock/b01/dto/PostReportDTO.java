package org.zerock.b01.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import org.zerock.b01.domain.PostReport;
import org.zerock.b01.domain.ReportReason;
import org.zerock.b01.domain.ReportStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class PostReportDTO { // 게시글 신고 목록(list), 신고 상세 페이지(read)용 DTO
    private Long cId; // 소속 커뮤니티 ID (기본키)
    private Long prId; // 게시글 신고 ID (기본키)
    private Long pid; // 게시글 ID (기본키)

    private String postTitle; // (신고 대상) 게시글 제목
    private String postContent; // (신고 대상) 게시글 본문
    private String postCreatedDate; // (신고 대상) 게시글 작성 날짜
    private String postWriterName; // (신고 대상) 이름
    private String postWriterId; // (신고 대상) ID
    private String postWriterProfileUrl; // (신고 대상) 프로필 url

    private String reporterName; // 신고자 이름
    private String reporterId; // 신고자 이름
    private String reporterProfileUrl; // 신고자 프로필 url

    // 신고대상자 집계
    private long writerTotalReports;    // 작성자별 누적 신고 수
    private long writerApprovedReports; // 작성자별 인정(삭제됨) 수

    private String reasonKor; // 한글로 변환된 신고 사유
    private String reason; // 신고 사유
    private String description; // 신고자 설명
    private String createdDate; // 신고 날짜

    private ReportStatus status; // 처리 상태
    private String statusKor; // 처리 상태
    private String adminMemo; // 관리자 메모

    private long PostTotalReports;

    private boolean hasBlockingReports;

    public ReportReason toReasonEnum() {
        return ReportReason.from(this.reason);  // ← 대소문자 허용 + 예외 메시지 통일
    }

    public static PostReportDTO fromEntity(PostReport entity) {
        return fromEntityWithCounts(entity, 0L, 0L);
    }

    public static PostReportDTO fromEntityWithCounts(PostReport entity,  long total, long approved) {
        return PostReportDTO.builder()
                .cId(entity.getPost().getCategory().getCommunity().getCId())
                .prId(entity.getPrId())
                .pid(entity.getPost().getPid())
                .postTitle(entity.getPost().getTitle())
                .postContent(stripHtmlAndTruncate(entity.getPost().getContent()))
                .postCreatedDate(formatDate(entity.getPost().getRegDate()))
                .postWriterName(entity.getPost().getWriter().getUName())
                .postWriterId(entity.getPost().getWriter().getUId())
                .postWriterProfileUrl(Optional.ofNullable(entity.getPost().getWriter().getUrl())
                        .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png"))
                .reporterName(entity.getReporter().getUName())
                .reporterId(entity.getReporter().getUId())
                .reporterProfileUrl(Optional.ofNullable(entity.getReporter().getUrl())
                        .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png"))
                .writerTotalReports(entity.getPost().getWriter().getTotalReports())
                .writerApprovedReports(entity.getPost().getWriter().getApprovedReports())
                .reason(entity.getReason().name())
                .reasonKor(getKorReason(entity.getReason()))
                .status(entity.getStatus())
                .statusKor(getKorStatus(entity.getStatus()))
                .adminMemo(entity.getAdminMemo())
                .description(entity.getDescription())
                .createdDate(formatDate(entity.getRegDate()))
                .build();
    }

    private static String getKorReason(ReportReason reason) {
        return switch (reason) {
            case SPAM -> "스팸";
            case HARASSMENT -> "괴롭힘 또는 혐오 발언";
            case MISINFORMATION -> "허위 정보";
            case POLITICS -> "정치";
            case MANAGEMENT -> "관리 미흡";
            case PROMOTION -> "홍보성";
            case OTHER -> "기타";
        };

    }

    private static String getKorStatus(ReportStatus status) {
        if (status == null) {
            return "미처리";
        }

        return switch (status) {
            case HIDDEN   -> "게시글 숨김";
            case REJECTED -> "반려됨";
            case DELETED  -> "삭제됨";
            // PENDING 포함 그 외는 모두 "미처리"
            default     -> "미처리";
        };
    }


    public static String formatDate(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd. HH:mm");
        return dateTime.format(formatter);
    }

    public static String stripHtmlAndTruncate(String html) {
        String text = html.replaceAll("<[^>]*>", ""); // HTML 태그 제거
        return text.length() > 100 ? text.substring(0, 100) + "..." : text;
    }
}
