package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Block;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.PageRequestDTO;
import org.zerock.b01.dto.PageResponseDTO;
import org.zerock.b01.repository.BlockRepository;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.BlockService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlockServiceImpl implements BlockService {
    private final CommunityRepository communityRepository;
    private final UserByRepository userByRepository;
    private final BlockRepository blockRepository;

    @Override
    public void blockUser(Long communityId, String userId, String managerId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 없습니다."));
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        // 권한 체크
        if (!community.getCreator().getUId().equals(managerId)) {
            throw new AccessDeniedException("해당 커뮤니티의 관리자가 아닙니다.");
        }

        // 중복 차단 방지
        if (!blockRepository.existsByCommunityAndUser(community, user)) {
            blockRepository.save(Block.builder()
                    .community(community)
                    .user(user)
                    .build());
        }
    }

    @Override
    @Transactional
    public void unblockUser(Long communityId, String userId, String managerId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 없습니다."));
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        // 권한 체크
        if (!community.getCreator().getUId().equals(managerId)) {
            throw new AccessDeniedException("해당 커뮤니티의 관리자가 아닙니다.");
        }

        blockRepository.deleteByCommunityAndUser(community, user);
    }

    @Override
    public boolean isBlocked(Long communityId, String userId) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("해당 커뮤니티가 없습니다."));
        UserBy user = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        return blockRepository.existsByCommunityAndUser(community, user);
    }

    public PageResponseDTO<CommunityUserDTO> getBlockedUsersPaged(Long cid, PageRequestDTO dto) {
        Community community = communityRepository.findById(cid)
                .orElseThrow(() -> new IllegalArgumentException("[커뮤니티 차단 목록 페이징] 존재하지 않는 커뮤니티"));

        Pageable pageable = dto.getPageable();

        Page<Block> pageResult = blockRepository.findByCommunityAndKeyword(
                community, dto.getKeyword(), pageable);

        List<CommunityUserDTO> dtoList = pageResult.getContent().stream()
                .map(block -> CommunityUserDTO.builder()
                        .userId(block.getUser().getUId())
                        .nickname(block.getUser().getUName())
                        .email(block.getUser().getUEmail())
                        .regDate(block.getRegDate().toLocalDate().toString())
                        .blocked(true)
                        .build())
                .toList();

        return PageResponseDTO.<CommunityUserDTO>withAll()
                .pageRequestDTO(dto)
                .dtoList(dtoList)
                .total((int) pageResult.getTotalElements())
                .build();
    }

}
