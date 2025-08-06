package org.zerock.b01.service;

import org.zerock.b01.dto.PostReportDTO;

public interface ReportService {
    void reportPost(PostReportDTO dto, String userId);
}
