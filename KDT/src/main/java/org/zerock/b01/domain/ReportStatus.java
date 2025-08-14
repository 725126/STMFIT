package org.zerock.b01.domain;

public enum ReportStatus {
    PENDING, // 미처리
    HIDDEN, // 신고 보류 (게시글 숨김)
    REJECTED, // 신고 반려
    DELETED; // 신고 승인 (게시글 삭제)
}
