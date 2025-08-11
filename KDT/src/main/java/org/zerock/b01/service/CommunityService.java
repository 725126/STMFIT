package org.zerock.b01.service;

import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.dto.CommunityDTO;

import java.util.List;
import java.time.LocalDateTime;

public interface CommunityService {
    String createCommunity(CommunityDTO dto, String loginUid);
    void renameCommunity(Long cid, String newName);
    void updateInviteUrl(String inviteUrl, Long communityId);
    List<CommunityDTO> findCreateCommunity(String uId);
    List<CommunityDTO> findFavoritesCommunity(String uId);
    List<CommunityDTO> findSearchCommunity(String query);
}
