package org.zerock.b01.serviceImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.CommunityDTO;
import org.zerock.b01.dto.PostReportDTO;
import org.zerock.b01.repository.CommunityRepository;
import org.zerock.b01.repository.PostReportRepository;
import org.zerock.b01.repository.PostRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.ReportService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    private final PostRepository postRepository;
    private final UserByRepository userByRepository;
    private final PostReportRepository postReportRepository;
    private final CommunityRepository communityRepository;

    @Override
    public void reportPost(PostReportDTO dto, String userId) {
        Post post = postRepository.findById(dto.getPid())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글입니다."));

        UserBy reporter = userByRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저 정보 없음"));

        if (dto.getDescription() != null && dto.getDescription().length() > 200) {
            throw new IllegalArgumentException("설명은 최대 200자까지 입력 가능합니다.");
        }

        if (postReportRepository.existsByPostAndReporter(post, reporter)) {
            throw new IllegalStateException("이미 신고한 게시글입니다.");
        }

        ReportReason reason;
        try {
            reason = dto.toReasonEnum();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("신고 사유가 유효하지 않습니다.");
        }

        PostReport report = PostReport.builder()
                .post(post)
                .reporter(reporter)
                .reason(reason)
                .description(dto.getDescription())
                .build();

        postReportRepository.save(report);
    }

    @Override
    public Page<PostReportDTO> getReportList(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("prId").descending());

        return postReportRepository.findAllWithPostAndUser(pageable)
                .map(PostReportDTO::fromEntity); // DTO 변환
    }

    @Override
    public Page<CommunityDTO> getReportCommunityList(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("cId").descending());
        String keyword = "%" + query + "%";
        return communityRepository.findCommunity(pageable, keyword)
                .map(CommunityDTO::fromEntity); // DTO 변환
    }

    @Override
    public List<PostReportDTO> getAllReports() {
        return postReportRepository.findAll().stream()
                .map(PostReportDTO::fromEntity)
                .collect(Collectors.toList());
    }

//    @Override
//    public Page<PostReportDTO> getFilterPagedReportList(ReportStatus status, String keyword, Pageable pageable) {
//
//        return postReportRepository.findByFilterPaged(status, keyword, pageable)
//                .map(PostReportDTO::fromEntity);
//    }


    @Override
    public PostReportDTO getReportDetail(Long prId) {
        PostReport report = postReportRepository.findById(prId)
                .orElseThrow(() -> new EntityNotFoundException("신고 내역을 찾을 수 없습니다."));

        return PostReportDTO.fromEntity(report);
    }

    @Transactional
    @Override
    public void updateReportStatus(Long prId, String statusStr, String memo, String adminUid) {
        PostReport report = postReportRepository.findById(prId)
                .orElseThrow(() -> new EntityNotFoundException("신고 내역이 없습니다."));

        ReportStatus status = ReportStatus.valueOf(statusStr);
        UserBy admin = userByRepository.findById(adminUid)
                .orElseThrow(() -> new EntityNotFoundException("관리자 정보 없음"));

        report.setStatus(status);
        report.setAdminMemo(memo);
        report.setAdmin(admin);
    }
}
