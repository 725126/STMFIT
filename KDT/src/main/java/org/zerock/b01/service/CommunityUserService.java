package org.zerock.b01.service;

import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;

public interface CommunityUserService {
    void blockUser(Long communityId, String userId, String managerId);
    void unblockUser(Long communityId, String userId, String managerId);
    boolean isBlocked(Long communityId, String userId);
    PageResponseDTO<CommunityUserDTO> getBlockedUsersPaged(Long cid, PageRequestDTO dto);
    CommunityUserType getUserType(Long communityId, String userId);
    void promoteToSubManager(Long communityId, String email, String managerId);
    void demoteToMember(Long communityId, String email, String managerId);
    void delegateManager(Long communityId, String email, String managerId);
}
