package org.zerock.b01.domain;

public enum ReportReason { // 신고 사유
    SPAM, // 스팸
    HARASSMENT, // 괴롭힘 혹은 혐오 발언
    MISINFORMATION, // 허위 정보
    POLITICS, //정치
    MANAGEMENT, // 관리 미흡
    PROMOTION, // 홍보성
    OTHER; // 기타

    public static ReportReason from(String value) {
        try {
            return ReportReason.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("신고 사유가 유효하지 않습니다.");
        }
    }
}
