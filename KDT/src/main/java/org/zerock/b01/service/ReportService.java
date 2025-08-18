package org.zerock.b01.service;

import org.springframework.data.domain.Page;
import org.zerock.b01.dto.CommunityDTO;
import org.springframework.data.domain.Pageable;
import org.zerock.b01.domain.ReportReason;
import org.zerock.b01.domain.ReportStatus;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.dto.ReportSummaryDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {
    void reportPost(PostReportDTO dto, String userId);

    List<PostReportDTO> getAllReports();

    PostReportDTO getReportDetail(Long prId);

    boolean updateReportStatus(Long prId, String statusStr, String memo, String adminUid, Boolean forceReject);

    // 신고 목록 페이징 구현
    Page<PostReportDTO> search(int page, int size,
                               String keyword, ReportStatus status, ReportReason reason,
                               LocalDate from, LocalDate to, String sort);

    ReportSummaryDTO summary(String keyword, ReportReason reason, LocalDate from, LocalDate to);

//    Map<String, Long> summary(String keyword, ReportReason reason,
//                              LocalDate from, LocalDate to);

}
