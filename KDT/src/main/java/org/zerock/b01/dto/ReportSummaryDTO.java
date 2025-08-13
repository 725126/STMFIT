package org.zerock.b01.dto;

public record ReportSummaryDTO(long total,
                               long today,
                               long PENDING,
                               long HIDDEN,
                               long REJECTED,
                               long DELETED) {
}
