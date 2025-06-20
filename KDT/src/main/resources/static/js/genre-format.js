// 기본 날짜 포맷은 'yyyy-MM-dd' 가정 (예: 2025-06-19)
// 1. 오늘 날짜와 입력 날짜의 일(day) 차이 계산 함수
function dateDiffFromNow(dateStr) {
    const inputDate = new Date(dateStr);
    const now = new Date();

    if (isNaN(inputDate)) return 0; // 잘못된 날짜면 0 반환

    // 날짜 차이 (밀리초)
    const diffTime = now - inputDate;

    // 밀리초 -> 일(day) 변환
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
}

// 2. 날짜 문자열 포맷 함수 (pattern은 제한적 지원, yyyy/MM/dd, yyyy-MM-dd, dd/MM/yyyy 등 간단한 치환만)
// 복잡한 포맷 필요하면 라이브러리 추천
function formatDate(dateStr, pattern) {
    const date = new Date(dateStr);
    if (isNaN(date)) return "";

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0'); // 월은 0부터 시작
    const day = String(date.getDate()).padStart(2, '0');

    // 아주 간단한 포맷 치환
    return pattern
        .replace('yyyy', year)
        .replace('MM', month)
        .replace('dd', day);
}
