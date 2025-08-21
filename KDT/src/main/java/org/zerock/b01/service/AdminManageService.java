package org.zerock.b01.service;

import org.springframework.data.domain.Page;
import org.zerock.b01.domain.CommunityUser;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.UserByDTO;

import java.util.List;

public interface AdminManageService {
    Page<CommunityDTO> getReportCommunityList(String query, int page, int size);
    void blockedCommunity(Long cId, boolean blocked);
    void blockedUser(String uId, boolean blocked, int days);
    List<CommunityUserDTO> findSubManager(Long cId);
    void dismissal(Long cId, String subManagerId);
    Page<UserByDTO> getUserList(String query, int page, int size);
}
