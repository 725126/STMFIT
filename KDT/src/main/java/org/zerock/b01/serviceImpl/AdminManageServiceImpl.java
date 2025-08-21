package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.CommunityUser;
import org.zerock.b01.domain.CommunityUserType;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.CommunityUserDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.CommunityUserRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.AdminManageService;

import java.util.List;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
public class AdminManageServiceImpl implements AdminManageService {

    private final UserByRepository userByRepository;
    private final CommunityRepository communityRepository;
    private final CommunityUserRepository communityUserRepository;

    @Override
    public Page<CommunityDTO> getReportCommunityList(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("cId").descending());
        String keyword = "%" + query + "%";

        return communityRepository.findCommunity(pageable, keyword)
                .map(community ->{
                    CommunityDTO dto = CommunityDTO.fromEntity(community);
                    dto.setManagerName(communityUserRepository.findCommunityManager(community.getCId()));
                    return dto;
                });
    }

    @Override
    public void blockedCommunity(Long cId, boolean blocked) {
        Community community = communityRepository.findCommunityByCId(cId)
                .orElseThrow(() -> new RuntimeException("커뮤니티 없음"));
        community.SetBlocked(!blocked);
        communityRepository.save(community);
    }

    @Override
    public void blockedUser(String uId, boolean blocked, int days) {
        UserBy userBy = userByRepository.findUserByUId(uId)
                .orElseThrow(() -> new RuntimeException("커뮤니티 없음"));
        userBy.setBlock(blocked, days);
        userByRepository.save(userBy);
    }

    @Override
    public List<CommunityUserDTO> findSubManager(Long cId){
        return communityUserRepository.findCommunityManagers(cId).stream().map(
                cu -> {
                    CommunityUserDTO dto = new CommunityUserDTO();
                    dto.setCuId(cu.getCuId());
                    dto.setUserId(cu.getUser().getUId());
                    return dto;
                }).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void dismissal(Long cId, String subManagerId) {
        // 기존 매니저를 부매니저로
        CommunityUser currentManager = communityUserRepository.findManager(cId)
                .orElseThrow(() -> new RuntimeException("매니저 없음"));
        currentManager.setType(CommunityUserType.SUB_MANAGER);

        // 선택한 부매니저를 매니저로
        CommunityUser newManager = communityUserRepository.findCommunityUser(cId, subManagerId)
                .orElseThrow(() -> new RuntimeException("부매니저 없음"));
        newManager.setType(CommunityUserType.MANAGER);

        communityUserRepository.save(currentManager);
        communityUserRepository.save(newManager);
    }

    @Override
    public Page<UserByDTO> getUserList(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("uId").descending());
        String keyword = "%" + query + "%";
        return userByRepository.findUser(pageable, keyword)
                .map(UserByDTO::fromEntity); // DTO 변환
    }
}
