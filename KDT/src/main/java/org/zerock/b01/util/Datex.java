package org.zerock.b01.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component("datex")
public class Datex {
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    public String dday(LocalDateTime target) {
        if (target == null) return "-";
        LocalDate today = LocalDate.now(KST);
        LocalDate targetDate = target.atZone(KST).toLocalDate(); // 시간 무시, 날짜 기준
        long diff = java.time.temporal.ChronoUnit.DAYS.between(today, targetDate);
        if (diff == 0) return "D-DAY";
        return (diff > 0) ? "D-" + diff : "D+" + Math.abs(diff);
    }

    public String dday(LocalDate target) {
        if (target == null) return "-";
        LocalDate today = LocalDate.now(KST);
        long diff = java.time.temporal.ChronoUnit.DAYS.between(today, target);
        if (diff == 0) return "D-DAY";
        return (diff > 0) ? "D-" + diff : "D+" + Math.abs(diff);
    }
}
