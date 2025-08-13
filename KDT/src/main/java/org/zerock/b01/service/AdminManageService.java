package org.zerock.b01.service;

import org.springframework.data.domain.Page;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.UserByDTO;

public interface AdminManageService {
    Page<CommunityDTO> getReportCommunityList(String query, int page, int size);
    Page<UserByDTO> getUserList(String query, int page, int size);
}
