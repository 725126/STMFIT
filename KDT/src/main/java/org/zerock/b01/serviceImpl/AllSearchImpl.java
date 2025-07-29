package org.zerock.b01.serviceImpl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.*;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.JPQLQuery;
import lombok.extern.log4j.Log4j2;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;
import org.zerock.b01.domain.*;
import org.zerock.b01.dto.CategoryDTO;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.PostDTO;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.AllSearch;
import org.zerock.b01.service.TimeService;

import java.time.format.DateTimeFormatter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
            // STR_TO_DATE는 유효하지 않은 날짜 문자열에 대해 NULL을 반환
            DateExpression<LocalDate> parsedReleaseDate = Expressions.dateTemplate(
                    LocalDate.class,
                    "STR_TO_DATE({0}, '%Y-%m-%d')", // 'yyyy-MM-dd' 형식으로 파싱 시도
                    game.releaseDate
            );

            // 오늘 날짜를 QueryDSL 표현식으로 가져옴
            LocalDate today = LocalDate.now();

            switch (status) {
                case "전체":
                    break;
                case "출시됨":
                    // releaseDate가 NULL이 아니고 (유효한 날짜 형식이고),
                    // 그 날짜가 오늘을 포함하여 이전에 출시된 경우
                    booleanBuilder.and(
                            game.releaseDate.isNotNull() // 원본 문자열이 null이 아니고
                                    .and(parsedReleaseDate.isNotNull()) // 날짜로 변환 가능하며
                                    .and(parsedReleaseDate.loe(today)) // <--- 이 부분이 추가됨! (오늘 포함 이전)
                    );
                    break;
                case "출시예정":
                default: // 출시예정 또는 알 수 없는 상태
                    // releaseDate가 NULL이거나, 비어있거나,
                    // STR_TO_DATE로 변환 실패 (유효한 날짜 형식이 아님),
                    // 또는 날짜는 유효하지만 오늘 이후인 경우
                    booleanBuilder.and(
                            game.releaseDate.isNull() // 원본 문자열이 null 이거나
                                    .or(game.releaseDate.eq("")) // 비어있거나
                                    .or(parsedReleaseDate.isNull()) // 날짜로 변환 불가능하거나
                                    .or(parsedReleaseDate.gt(today)) // <--- 이 부분이 추가됨! (오늘 이후)
                    );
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

    @Override
    public Page<PostDTO> myPageSearchWithAll(String[] types, String keyword, String myPageListType, String uId, Pageable pageable) {
        QPost post = QPost.post; // Post 엔티티에 대한 QueryDSL 쿼리 객체
        JPQLQuery<Post> query = from(post); // QPost를 기반으로 쿼리 시작

        BooleanBuilder booleanBuilder = new BooleanBuilder();

        // 사용자 ID 조건 추가 (네 코드에는 uId로 필터링하는 부분이 없지만, 이전에 말한 요구사항에 따라 추가함)
        if (uId != null) {
            // Post 엔티티에 'writer' 필드가 있고, 그 writer 엔티티에 'uid' 필드가 있다고 가정
            query.where(post.writer.uId.eq(uId));
        }


        // ⭐⭐ 여기다가 JOIN FETCH를 추가해야 해! ⭐⭐
        // JPQLQuery는 `from()` 또는 `query` 다음에 `.join()`을 사용하고 `.fetchJoin()`을 체인해서 사용한단다!

        // 1. Post와 Category를 FETCH JOIN
        query.join(post.category).fetchJoin();

        // 2. Category와 Community를 FETCH JOIN (Category에 community 필드가 있어야 해!)
        query.join(post.category.community).fetchJoin();

        // 3. Community와 Game을 FETCH JOIN (Community에 game 필드가 있어야 해!)
        query.join(post.category.community.game).fetchJoin();

        // 4. Post와 Writer를 FETCH JOIN (만약 Post에 writer 필드가 있다면)
        // query.join(post.writer).fetchJoin();

        // +++ 주의! Tag는 @ManyToMany라서 fetch join 시 데이터 뻥튀기(카테시안 곱)가 될 수 있어 주의해야 해!
        // +++ 일반적으로 컬렉션(Set, List) Fetch Join은 하나만 사용하는 것이 좋아!
        // +++ 여러 컬렉션 fetch join이 필요하면 batch size나 DTO Projections 고려
        // +++ 만약 태그도 FETCH JOIN 하고 싶다면, developers 또는 tags 중 하나만 해야 함.
        // query.join(post.tags).fetchJoin(); // 예를 들면 이렇게!

        query.where(booleanBuilder) // 기존 조건 적용 (필요시)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize());

        List<Post> resultList = query.fetch(); // <-- 이제 이 시점에 필요한 모든 연관 데이터가 로드된다!

        long total = from(post) // Total Count 쿼리에도 fetchJoin이 필요할지는 경우에 따라 다름.
                // 일반적으로 count 쿼리는 join만 하고 fetchJoin은 안함 (성능 때문에).
                // 하지만 필요한 경우 동일하게 적용 가능.
                .where(booleanBuilder)
                .fetchCount();

        // ... (DTO 매핑 로직은 이전처럼 Post 엔티티에서 데이터를 뽑아다가 DTO에 채우면 돼!
        //     이제 myPost.getCategory().getCommunity().getGame().getName() 이런 체인 호출도 안전하다!)
        List<PostDTO> dtoList = resultList.stream()
                .map(myPost -> PostDTO.builder()
                        .pId(myPost.getPid())
                        .thumbnailUrl(myPost.getThumbnailUrl()) // null이 아님을 확인
                        .title(myPost.getTitle())
                        .content(myPost.getContent())
                        .timeAgo(TimeService.calculateTimeAgo(myPost.getRegDate()))
                        .commentCount(myPost.getCommentCount())
                        // 이제 category, community, game 객체가 모두 초기화된 상태일 것임
                        .categoryDTO(myPost.getCategory() != null ? new CategoryDTO(myPost.getCategory()) : null)
                        // 필요하면 gameName도 이렇게 가져올 수 있겠지!
                        // .gameName(myPost.getCategory() != null && myPost.getCategory().getCommunity() != null && myPost.getCategory().getCommunity().getGame() != null ? myPost.getCategory().getCommunity().getGame().getName() : null)
                        .build())
                .collect(Collectors.toList());


        return new PageImpl<>(dtoList, pageable, total);
    }
}
