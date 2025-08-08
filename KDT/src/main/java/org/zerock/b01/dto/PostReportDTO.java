package org.zerock.b01.dto;

import lombok.*;
import org.zerock.b01.domain.PostReport;
import org.zerock.b01.domain.ReportReason;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class PostReportDTO {
    private Long prId;
    private Long pid;
    private String postTitle;
    private String postContent;
    private String reporterName;
    private String reporterProfileImageUrl;
    private String reasonKor; // 한글로 변환된 신고 사유
    private String reason; // 문자열로 받아서 enum으로 변환
    private String description;
    private String createdDate;

    public ReportReason toReasonEnum() {
        return ReportReason.from(this.reason);  // ← 대소문자 허용 + 예외 메시지 통일
    }

    public static PostReportDTO fromEntity(PostReport entity) {
        return PostReportDTO.builder()
                .prId(entity.getPrId())
                .pid(entity.getPost().getPid())
                .postTitle(entity.getPost().getTitle())
                .postContent(entity.getPost().getContent())
                .reporterName(entity.getReporter().getUName())
                .reporterProfileImageUrl(entity.getReporter().getUrl())
                .reasonKor(getKorReason(entity.getReason()))
                .description(entity.getDescription())
                .createdDate(entity.getPost().getRegDate().toLocalDate().toString()) // 또는 별도 createdDate 필드 추가 필요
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
}
