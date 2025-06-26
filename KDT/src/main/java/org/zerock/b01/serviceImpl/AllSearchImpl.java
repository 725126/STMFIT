package org.zerock.b01.serviceImpl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.StringTemplate;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.JPQLQuery;
import lombok.extern.log4j.Log4j2;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.AllSearch;
import java.time.format.DateTimeFormatter;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;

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

    private int parseInt(String priceStr) {
        int priceInt = 0;
        try {
            if (priceStr != null && !priceStr.isEmpty()) {
                // 쉼표와 "원" 제거 후 숫자로 변환
                String cleanedPrice = priceStr.replaceAll(",", "").replaceAll("원", "").trim();
                priceInt = Integer.parseInt(cleanedPrice);
            }
        } catch (NumberFormatException e) {
            log.warn("가격 파싱 실패: {}", priceStr);
        }
        return priceInt;
    }

    GameRepository gameRepository;

    @Override
    public Page<GameDTO> gameSearchWithAll(String[] types, String keyword, String appId, String name, String thumbnailUrl, String gameUrl,
                                           String demo, String rating, String reviewScore, String reviewCount, String price,
                                           String originalPrice, String discount, String releaseDate, String modDate, String regDate,
                                           String developer, boolean communityCheck, boolean koreanSupport, Set<String> tags, String sort, String status, Pageable pageable){
        QGame game = QGame.game;
        JPQLQuery<Game> query = from(game);
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        // 가격 문자열을 숫자로 변환하기 위한 공통 QueryDSL 표현식
        StringTemplate cleanedPriceString = Expressions.stringTemplate("REPLACE({0}, {1}, {2})", game.price, ",", "");
        NumberExpression<Integer> priceAsInt = Expressions.numberTemplate(
                Integer.class,
                "CAST({0} AS Integer)",
                cleanedPriceString
        );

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

        if (communityCheck) {
            QCommunity community = QCommunity.community;

            booleanBuilder.and(
                    JPAExpressions.selectOne()
                            .from(community)
                            .where(community.game.appid.eq(game.appid))
                            .exists() // 그런 Community가 하나라도 존재하면 true
            );
        }

        if (price != null && !price.isEmpty()) {

            switch (price) {
                case "전체":
                    // "전체"는 필터링 없음
                    break;
                case "무료":
                    // 가격이 "0"인 경우
                    booleanBuilder.and(game.price.isNotNull().and(game.price.eq("0")));
                    break;
                case "2만원 이하":
                    // 1원부터 20000원까지 (무료는 위에서 처리했으니 1부터 시작)
                    booleanBuilder.and(priceAsInt.between(1, 20000));
                    break;
                case "2만원 ~ 4만원":
                    booleanBuilder.and(priceAsInt.between(20000, 40000));
                    break;
                case "4만원 ~ 8만원":
                    booleanBuilder.and(priceAsInt.between(40000, 80000));
                    break;
                case "8만원 이상":
                    booleanBuilder.and(priceAsInt.goe(80000));
                    break;
                default: // 사용자가 직접 입력한 가격 범위 처리
                    if (price.contains("~")) { // "X원 ~ Y원" 형식
                        String[] parts = price.split("~");
                        if (parts.length == 2) {
                            int minPrice = parseInt(parts[0].trim());
                            int maxPrice = parseInt(parts[1].trim());
                            booleanBuilder.and(priceAsInt.between(minPrice, maxPrice));
                        } else {
                            log.warn("잘못된 사용자 지정 가격 범위 형식 (예상: X원 ~ Y원): {}", price);
                        }
                    } else if (price.contains("이상")) { // "X원 이상" 형식
                        String numStr = price.replace("이상", "").trim();
                        int minPrice = parseInt(numStr);
                        booleanBuilder.and(priceAsInt.goe(minPrice));
                    } else if (price.contains("이하")) { // "X원 이하" 형식
                        String numStr = price.replace("이하", "").trim();
                        int maxPrice = parseInt(numStr);
                        booleanBuilder.and(priceAsInt.loe(maxPrice));
                    } else {
                        log.warn("인식할 수 없는 사용자 지정 가격 형식: {}", price);
                        // 어떤 필터도 적용하지 않거나, 필요하다면 기본 동작을 추가할 수 있어.
                    }
                    break;
            }
        }


        if (status != null && !status.isEmpty()) {
            switch (status) {
                case "전체":
                    break;
                case "출시예정":
                    booleanBuilder.and(
                            game.releaseDate.eq("")
                                    .or(game.releaseDate.isNull()));
                    break;
                case "출시됨":
                default:
                    booleanBuilder.and(game.releaseDate.ne("").and(game.releaseDate.isNotNull()));
                    break;
            }
        }

        if (sort != null) {
            switch (sort) {
                case "최신":
                    query.orderBy(game.releaseDate.desc());
                    break;
                case "인기":
                    query.orderBy(game.releaseDate.desc()); // 인기도 척도에 따라 가져오기
                    break;
                case "평가":
                    query.orderBy(
                            new CaseBuilder()
                                    .when(game.rating.eq("압도적으로 긍정적")).then(1)
                                    .when(game.rating.eq("매우 긍정적")).then(2)
                                    .when(game.rating.eq("긍정적")).then(3)
                                    .when(game.rating.eq("대체로 긍정적")).then(4)
                                    .when(game.rating.eq("복합적")).then(5)
                                    .when(game.rating.eq("대체로 부정적")).then(6)
                                    .when(game.rating.eq("부정적")).then(7)
                                    .when(game.rating.eq("매우 부정적")).then(8)
                                    .when(game.rating.eq("압도적으로 부정적")).then(9)
                                    .otherwise(10)
                                    .asc()
                    );
                    break;
                case "낮은 가격":
                    query.orderBy(game.reviewCount.desc());
                    break;
                case "높은 가격":
                    query.orderBy(game.reviewCount.desc());
                    break;
                case "이름":
                    query.orderBy(game.reviewCount.desc());
                    break;

                // 등등 필요한 정렬 추가
                default:
                    query.orderBy(game.releaseDate.desc());
                    break;
            }
        } else {
            query.orderBy(game.releaseDate.desc());
        }

        query.where(booleanBuilder);
        query.offset(pageable.getOffset());
        query.limit(pageable.getPageSize());
//        query.orderBy(game.regDate.desc());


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

        log.info("서치 작동여부 확인 {}", dtoList);

        return new PageImpl<>(dtoList, pageable, total);
    }
}
