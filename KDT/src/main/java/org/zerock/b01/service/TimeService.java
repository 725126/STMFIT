package org.zerock.b01.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Log4j2
@Service
public class TimeService {
    public static String calculateTimeAgo(LocalDateTime regDate) {
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(regDate, now);

        if (duration.toMinutes() < 1) {
            return "방금 전";
        } else if (duration.toHours() < 1) {
            return duration.toMinutes() + "분 전";
        } else if (duration.toHours() < 24) {
            return duration.toHours() + "시간 전";
        } else {
            return duration.toDays() + "일 전";
        }
    }

    public static long calculateScore(long actScore, long bet, String type, String gameCalculate) {
        long complexScore = 0;
        long score = actScore;

        switch (type) {
            case "post":
                complexScore = 100;
                break;
            case "comment":
                complexScore = 20;
                break;
            case "odd":
                complexScore = bet;
                break;
            case "stock":
                break;
            default:
                break;
        }

        switch (gameCalculate) {
            case "add":
                score += complexScore;
                break;
            case "sub":
                score -= complexScore;
                break;
            case "mul":
                score *= complexScore;
                break;
            case "div":
                score /= complexScore;
                break;
            default:
                break;
        }

        return score;
    }
}
