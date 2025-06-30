package org.zerock.b01.service;

import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.dto.CommunityDTO;

public interface CommunityService {
    String createCommunity(CommunityDTO dto, String loginUid);
    void renameCommunity(Long cid, String newName);
    void updateInviteUrl(String inviteUrl, Long communityId);
}
