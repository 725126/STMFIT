package org.zerock.b01.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateReportRequest(@NotBlank(message = "status는 필수입니다.") String status,
                                  @Size(max = 1000, message = "메모는 1000자 이하여야 합니다.") String memo,
                                  Boolean forceReject) {
}
