package org.zerock.b01.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.zerock.b01.domain.PointRank;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.PointRankDTO;
import org.zerock.b01.repository.PointRankRepository;
import org.zerock.b01.repository.UserByRepository;
import org.zerock.b01.service.PointService;
import org.zerock.b01.service.TimeService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Log4j2
@RequiredArgsConstructor
@Transactional
public class PointServiceImpl implements PointService {

    private final ModelMapper modelMapper;
    private final PointRankRepository pointRankRepository;
    private final UserByRepository userByRepository;

    public String oddPoint(String uId, String betAmount, String point){
        long resultScore;
        UserBy userBy = userByRepository.findByUId(uId).orElseThrow(() -> new IllegalArgumentException("해당유저 없음"));
        long bet = Long.parseLong(betAmount);
        long betForSave = Long.parseLong(betAmount);
        long pts = Long.parseLong(point);

        if(bet > pts){
            resultScore = TimeService.calculateScore(userBy.getActScore(), bet, "odd", "sub");
            bet *= -1;
        } else{
            resultScore = TimeService.calculateScore(userBy.getActScore(), bet, "odd", "add");
        }

        PointRank pointRank = pointRankRepository.findByUId(uId).orElseThrow(() -> new RuntimeException("해당유저 없음"));

        if(pointRank == null){
            PointRank pr = PointRank.builder()
                    .rankPoint(betForSave)
                    .odd(bet > 0)
                    .userBy(userBy)
                    .build();

            pointRankRepository.save(pr);
        } else{
            if(betForSave > pointRank.getRankPoint()){
                pointRank.setRankPoint(betForSave);
                pointRank.setOdd(bet > 0);
            }
        }

        userBy.calculate("odd", bet, "add");

        return String.valueOf(resultScore);
    }

    public Boolean moneyCheck(String uId, String betAmount){
        log.info("아이디확인 {}", uId);
        UserBy userBy = userByRepository.findByUId(uId).orElseThrow(() -> new IllegalArgumentException("해당유저 없음"));
        return userBy.getActScore() >= Long.parseLong(betAmount);
    }

    public List<PointRankDTO> getDTOs() {

        List<PointRank> points = pointRankRepository.findAll();
        List<PointRankDTO> dto = new ArrayList<>();

        for (PointRank pointRank : points) {
            PointRankDTO mappedDto = modelMapper.map(pointRank, PointRankDTO.class);
            // 수동으로 userName 세팅
            if (pointRank.getUserBy() != null) {
                mappedDto.setUserName(pointRank.getUserBy().getUName());
            }
            dto.add(mappedDto);
        }

        // 절대값 기준 내림차순 정렬 후 상위 5개 추출
        return dto.stream()
                .sorted((a, b) -> Long.compare(Math.abs(b.getRankPoint()), Math.abs(a.getRankPoint())))
                .limit(5)
                .collect(Collectors.toList());
    }
}
