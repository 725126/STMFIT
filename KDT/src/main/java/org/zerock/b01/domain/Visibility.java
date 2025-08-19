package org.zerock.b01.domain;

public enum Visibility {
    PUBLIC,   // 공개
    HIDDEN,   // 관리자 숨김
    DELETED,   // 완전 삭제 처리
    PENDING_RESTORE // 복원 예정
}
