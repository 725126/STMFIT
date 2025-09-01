package org.zerock.b01.util;

import org.springframework.stereotype.Component;

@Component
public class NumberFormat {

    /**
     * 숫자를 한국식 축약 표기로 변환
     * @param number 변환할 숫자
     * @return 변환된 문자열 (예: 29000 -> "2.9만", 9500 -> "9.5천")
     */
    public String formatToKoreanUnit(long number) {
        if (number < 1_000) {
            // 세 자리 이하 → 그대로
            return String.format("%,d", number);
        } else if (number < 10_000) {
            // 1,000 ~ 9,999 → "x천"
            double value = number / 1_000.0;
            return trimTrailingZero(String.format("%.1f천", value));
        } else if (number < 100_000_000) {
            // 1만 ~ 1억 미만 → "x만"
            double value = number / 10_000.0;
            return trimTrailingZero(String.format("%.1f만", value));
        } else if (number < 1_0000_0000_0000L) {
            // 1억 ~ 1조 미만 → "x억"
            double value = number / 100_000_000.0;
            return trimTrailingZero(String.format("%.1f억", value));
        } else {
            // 1조 이상 → "x조"
            double value = number / 1_0000_0000_0000L;
            return trimTrailingZero(String.format("%.1f조", value));
        }
    }

    /**
     * 소수점이 .0으로 끝날 경우 제거
     */
    private String trimTrailingZero(String value) {
        return value.replaceAll("\\.0([백천만억조])", "$1");
    }
}
