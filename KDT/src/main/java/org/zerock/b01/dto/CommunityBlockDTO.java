package org.zerock.b01.dto;

import lombok.*;
import org.zerock.b01.domain.CommunityBlock;
import org.zerock.b01.domain.ReportReason;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class CommunityBlockDTO {
    private Long cbId;
    private Long cId;
    private String name;
    private String reason;
    private String reasonKor;
    private boolean blocked;

    public ReportReason toReasonEnum() {
        return ReportReason.from(this.reason);  // ← 대소문자 허용 + 예외 메시지 통일
    }

    public static CommunityBlockDTO fromEntity(CommunityBlock entity) {
        return CommunityBlockDTO.builder()
                .cbId(entity.getCbId())
                .cId(entity.getCommunity().getCId())
                .name(entity.getCommunity().getName())
                .reasonKor(getKorReason(entity.getReason()))
                .blocked(entity.isBlocked())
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
