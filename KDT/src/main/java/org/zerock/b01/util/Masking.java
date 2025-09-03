package org.zerock.b01.util;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component("mask")
public class Masking {
    /** 예) hong@example.com -> h**g@e******.com */
    public String email(String email) {
        if (!StringUtils.hasText(email) || !email.contains("@")) return "-";
        int at = email.indexOf('@');
        String local = email.substring(0, at);
        String domain = email.substring(at + 1);

        String maskedLocal = maskMiddle(local, 1, local.length() > 2 ? 1 : 0);
        String maskedDomain = maskDomain(domain);
        return maskedLocal + "@" + maskedDomain;
    }

    /** 가운데만 * 처리 (앞 keepStart, 뒤 keepEnd 보존) */
    private String maskMiddle(String s, int keepStart, int keepEnd) {
        int n = s.length();
        if (n <= keepStart + keepEnd) {
            keepStart = Math.min(keepStart, n);
            keepEnd = Math.max(0, n - keepStart);
        }
        StringBuilder sb = new StringBuilder(n);
        sb.append(s, 0, keepStart);
        for (int i = keepStart; i < n - keepEnd; i++) sb.append('*');
        if (keepEnd > 0) sb.append(s, n - keepEnd, n);
        return sb.toString();
    }

    /** 도메인은 마지막 TLD 그대로 두고 앞 라벨들만 첫 글자 외 * 처리 */
    private String maskDomain(String domain) {
        String[] parts = domain.split("\\.");
        if (parts.length == 0) return "***";
        for (int i = 0; i < parts.length - 1; i++) {
            String p = parts[i];
            parts[i] = p.isEmpty() ? "" : maskMiddle(p, 1, 0);
        }
        return String.join(".", parts);
    }
}
