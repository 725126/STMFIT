package org.zerock.b01.serviceImpl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.JPQLQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.allDTO.*;
import org.zerock.b01.repository.TagRepository;
import org.zerock.b01.service.AllSearch;
import java.time.format.DateTimeFormatter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
public class AllSearchImpl extends QuerydslRepositorySupport implements AllSearch {

    public AllSearchImpl() {
        super(UserBy.class);
    }

    private LocalDate parseDate(String dateStr) {
        try {
            if (dateStr != null && !dateStr.isEmpty()) {
                return LocalDate.parse(dateStr); // yyyy-MM-dd 형식 기준
            }
        } catch (Exception e) {
            log.warn("날짜 파싱 실패: {}", dateStr);
        }
        return null;
    }

    @Override
    public Page<GameDTO> gameSearchWithAll(String[] types, String keyword, String appId, String name, String thumbnailUrl, String gameUrl,
                                           String demo, String rating, String reviewScore, String reviewCount, String price,
                                           String originalPrice, String discount, String releaseDate, String modDate, String regDate,
                                           String developer, boolean koreanSupport, Set<String> tags, String sort, Pageable pageable){

        QGame game = QGame.game;
        JPQLQuery<Game> query = from(game);
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        // keyword로 여러 필드 검색
        if (keyword != null && !keyword.isEmpty()) {
            booleanBuilder.and(game.appid.contains(keyword))
                    .or(game.name.contains(keyword));
        }

        if (name != null && !name.isEmpty()) {
            booleanBuilder.and(game.name.contains(name));
        }

        if(discount.equals("true")) {
            booleanBuilder.and(game.discount.isNotNull());
            booleanBuilder.and(game.discount.ne("").and(game.discount.ne("0")));
        }

        if (koreanSupport) {
            booleanBuilder.and(game.koreanSupport.isTrue());
        }

        if (tags != null && !tags.isEmpty() && !tags.contains("전체")) {
            for (String tag : tags) {
                booleanBuilder.and(game.tags.any().tagId.eq(tag));
            }
        }


        query.where(booleanBuilder);
        query.offset(pageable.getOffset());
        query.limit(pageable.getPageSize());
//        query.orderBy(game.regDate.desc());

        if (sort != null) {
            switch (sort) {
                case "최신":
                    query.orderBy(game.releaseDate.desc());
                    break;
                case "수정일순":
                    query.orderBy(game.modDate.desc());
                    break;
                case "리뷰많은순":
                    query.orderBy(game.reviewCount.desc());
                    break;
                // 등등 필요한 정렬 추가
                default:
                    query.orderBy(game.regDate.desc());
                    break;
            }
        } else {
            query.orderBy(game.releaseDate.desc());
        }


        List<Game> resultList = query.fetch();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        List<GameDTO> dtoList = resultList.stream()
                .map(gameDomain -> GameDTO.builder()
                        .appid(gameDomain.getAppid())
                        .name(gameDomain.getName())
                        .demo(gameDomain.getDemo())
                        .thumbnailUrl(gameDomain.getThumbnailUrl())
                        .gameUrl(gameDomain.getGameUrl())
                        .rating(gameDomain.getRating())
                        .reviewScore(gameDomain.getReviewScore())
                        .reviewCount(gameDomain.getReviewCount())
                        .price(gameDomain.getPrice())
                        .originalPrice(gameDomain.getOriginalPrice())
                        .discount(gameDomain.getDiscount())
                        .releaseDate(gameDomain.getReleaseDate())
                        .modDate(gameDomain.getModDate() != null ? gameDomain.getModDate().format(formatter) : null)
                        .regDate(gameDomain.getRegDate() != null ? gameDomain.getRegDate().format(formatter) : null)
                        .developer(developer)
                        .koreanSupport(gameDomain.isKoreanSupport())
                        .tags(
                                gameDomain.getTags() != null ?
                                        gameDomain.getTags().stream()
                                                .map(Tag::getTagId)
                                                .collect(Collectors.toSet())
                                        : null
                        )
                        .build())
                .collect(Collectors.toList());

        // 전체 개수
        // 카운트용 별도 쿼리 생성
        JPQLQuery<Game> countQuery = from(game).where(booleanBuilder);
        long total = countQuery.fetchCount();

        return new PageImpl<>(dtoList, pageable, total);
    }
}
