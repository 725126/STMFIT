package org.zerock.b01.serviceImpl;

import groovy.util.logging.Log4j2;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.UserByDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.AdminManageService;

@Log4j2
@Service
@RequiredArgsConstructor
public class AdminManageServiceImpl implements AdminManageService {

    private final UserByRepository userByRepository;
    private final CommunityRepository communityRepository;

    @Override
    public Page<CommunityDTO> getReportCommunityList(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("cId").descending());
        String keyword = "%" + query + "%";
        return communityRepository.findCommunity(pageable, keyword)
                .map(CommunityDTO::fromEntity); // DTO 변환
    }

    @Override
    public Page<UserByDTO> getUserList(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("uId").descending());
        String keyword = "%" + query + "%";
        return userByRepository.findUser(pageable, keyword)
                .map(UserByDTO::fromEntity); // DTO 변환
    }
}
