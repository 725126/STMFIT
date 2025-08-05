package org.zerock.b01.service;

import jakarta.transaction.Transactional;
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

    // 1. 부매니저 지정
    @Transactional
    void promoteToSubManager(Long communityId, String email, String managerId);

    // 2. 부매니저 권한 해제
    @Transactional
    void demoteToMember(Long communityId, String email, String managerId);

    // 3. 매니저 권한 위임
    @Transactional
    void delegateManager(Long communityId, String email, String managerId);

    boolean hasManagerRole(Long communityId, String userId);
}
