package org.zerock.b01.dto;

import lombok.*;
import org.zerock.b01.domain.ReportReason;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class PostReportDTO {
    private Long pid;
    private String reason; // 문자열로 받아서 enum으로 변환
    private String description;

    public ReportReason toReasonEnum() {
        return ReportReason.from(this.reason);  // ← 대소문자 허용 + 예외 메시지 통일
    }
}
