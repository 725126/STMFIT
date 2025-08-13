package org.zerock.b01.service;

import org.springframework.data.domain.Page;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.PostReportDTO;

import java.util.List;

public interface ReportService {
    void reportPost(PostReportDTO dto, String userId);

    Page<PostReportDTO> getReportList(int page, int size);
    Page<CommunityDTO> getReportCommunityList(String query, int page, int size);

    PostReportDTO getReportDetail(Long prId);

    void updateReportStatus(Long prId, String statusStr, String memo, String adminUid);

    List<PostReportDTO> getAllReports();
}
