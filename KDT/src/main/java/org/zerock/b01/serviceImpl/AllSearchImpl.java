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
import org.zerock.b01.dto.*;
import org.zerock.b01.repository.GameRepository;
import org.zerock.b01.service.AllSearch;
import org.zerock.b01.service.TimeService;

import java.time.format.DateTimeFormatter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
public class AllSearchImpl extends QuerydslRepositorySupport implements AllSearch {

    public AllSearchImpl() {
        super(Post.class);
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
                                           String developer, boolean communityCheck, boolean koreanSupport, Set<String> tags, String sort, String status, Pageable pageable) {
        QGame game = QGame.game;
        JPQLQuery<Game> query = from(game);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        LocalDate today = LocalDate.now();

        // 가격 문자열을 숫자로 변환하기 위한 공통 QueryDSL 표현식
        StringTemplate cleanedPriceString = Expressions.stringTemplate("REPLACE({0}, {1}, {2})", game.price, ",", "");
        NumberExpression<Integer> priceAsInt = Expressions.numberTemplate(
                Integer.class,
                "CAST({0} AS Integer)",
                cleanedPriceString
        );

        // keyword로 여러 필드 검색
        if (keyword != null && !keyword.isEmpty()) {
            BooleanBuilder keywordBuilder = new BooleanBuilder();
            keywordBuilder.or(game.appid.contains(keyword));
            keywordBuilder.or(game.name.contains(keyword));
            booleanBuilder.and(keywordBuilder);
        }

        if (name != null && !name.isEmpty()) {
            booleanBuilder.and(game.name.contains(name));
        }

        if (discount.equals("true")) {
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

        String todayStr = today.toString();

        BooleanExpression isDbReleaseDateFuture = Expressions.booleanTemplate(
                "FUNCTION('DATE', {0}) > FUNCTION('DATE', {1})",
                game.releaseDate,
                Expressions.constant(todayStr)
        );

        BooleanExpression isDbReleaseDateValidAndPastOrToday = Expressions.booleanTemplate(
                "FUNCTION('DATE', {0}) IS NOT NULL AND FUNCTION('DATE', {0}) != '0000-00-00' AND FUNCTION('DATE', {0}) <= FUNCTION('DATE', {1})",
                game.releaseDate,
                Expressions.constant(todayStr)
        );

        BooleanExpression isDbReleaseDateNotValidOrUpcomingString = game.releaseDate.isNull()
                .or(game.releaseDate.eq(""))
                .or(game.releaseDate.eq("출시예정"))
                .or(Expressions.booleanTemplate("FUNCTION('DATE', {0}) IS NULL", game.releaseDate))
                .or(isDbReleaseDateFuture);


        if (releaseDate != null && !releaseDate.isEmpty()) {
            BooleanBuilder releaseDateLogicConditions = new BooleanBuilder();

            BooleanExpression statusIsUpcomingExpression = Expressions.stringTemplate("{0}", Expressions.constant("출시예정"))
                    .eq(Expressions.stringTemplate("{0}", Expressions.constant(status)));
            BooleanExpression statusIsNotUpcomingExpression = Expressions.stringTemplate("{0}", Expressions.constant("출시예정"))
                    .ne(Expressions.stringTemplate("{0}", Expressions.constant(status)));

            // 🌟🌟🌟 여기서 수정! status == null || status.isEmpty() 부분을 BooleanExpression으로 변환 🌟🌟🌟
            BooleanExpression isStatusParamEmptyOrNull = (status == null || status.isEmpty()) ? Expressions.TRUE : Expressions.FALSE;


            releaseDateLogicConditions.or(
                    isDbReleaseDateNotValidOrUpcomingString.and(statusIsUpcomingExpression)
            );

            releaseDateLogicConditions.or(
                    isDbReleaseDateValidAndPastOrToday
                            .and(game.releaseDate.eq(Expressions.constant(releaseDate)))
                            .and(statusIsNotUpcomingExpression.or(isStatusParamEmptyOrNull)) // 수정된 부분 적용
            );
            booleanBuilder.and(releaseDateLogicConditions);
        } else {
            if (status != null && !status.isEmpty()) {
                if (status.equals("출시예정")) {
                    booleanBuilder.and(isDbReleaseDateNotValidOrUpcomingString);
                } else {
                    booleanBuilder.and(isDbReleaseDateNotValidOrUpcomingString.not());
                }
            }
        }

        query.where(booleanBuilder);

        if (price != null && !price.isEmpty()) {

            switch (price) {
                case "전체":
                    // "전체"는 필터링 없음
                    break;
                case "무료":
                    // 가격이 "0"인 경우
                    booleanBuilder.and(game.price.isNotNull().and(game.price.eq("0")))
                            .and(Expressions.booleanTemplate(
                                    "lower({0}) not like {1}", game.price, "%demo%"
                            ))
                            .and(Expressions.booleanTemplate(
                                    "lower({0}) not like {1}", game.price, "%무료%"
                            ));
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

            switch (status) {
                case "전체":
                    break;
                case "출시됨":
                    booleanBuilder.and(
                            game.releaseDate.isNotNull() // 원본 문자열이 null이 아니고
                                    .and(parsedReleaseDate.isNotNull()) // 날짜로 변환 가능하며
                                    .and(parsedReleaseDate.loe(today)) // <--- 이 부분이 추가됨! (오늘 포함 이전)
                    );
                    break;
                case "출시예정":
                default:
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
                    query.orderBy(
                            new CaseBuilder()
                                    .when(game.releaseDate.isNull().or(game.releaseDate.eq(""))).then(1_000_000) // 맨 뒤
                                    .otherwise(0) // 정상 값은 앞
                                    .asc()
                    );
                    query.orderBy(game.releaseDate.desc()); // 정상 날짜는 내림차순
                    break;
                case "인기":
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
                case "평가":
                    break;
                case "낮은 가격":
                    query.where(
                                    game.price.isNotNull()
                                            .and(game.price.notIn("0"))
                                            .and(Expressions.booleanTemplate(
                                                    "lower({0}) not like {1}", game.price, "%demo%"
                                            ))
                                            .and(Expressions.booleanTemplate(
                                                    "lower({0}) not like {1}", game.price, "%무료%"
                                            ))
                            )
                            .orderBy(
                                    Expressions.numberTemplate(
                                            Integer.class,
                                            "replace({0}, ',', '')",
                                            game.price
                                    ).asc()
                            );
                    break;
                case "높은 가격":
                    query.where(
                                    game.price.isNotNull()
                                            .and(game.price.notIn("0"))
                                            .and(Expressions.booleanTemplate(
                                                    "lower({0}) not like {1}", game.price, "%demo%"
                                            ))
                                            .and(Expressions.booleanTemplate(
                                                    "lower({0}) not like {1}", game.price, "%무료%"
                                            ))
                            )
                            .orderBy(
                                    Expressions.numberTemplate(
                                            Integer.class,
                                            "replace({0}, ',', '')",
                                            game.price
                                    ).desc()
                            );
                    break;
                case "이름":
                    query.orderBy(game.name.asc());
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

        String datePattern = "^\\d{4}-\\d{2}-\\d{2}$";

        if ("출시예정".equals(status)) {
            resultList = resultList.stream()
                    .filter(g -> g.getReleaseDate() == null
                            || g.getReleaseDate().isEmpty()
                            || !g.getReleaseDate().matches(datePattern))
                    .toList();
        } else {
            resultList = resultList.stream()
                    .filter(g -> g.getReleaseDate() != null
                            && g.getReleaseDate().matches(datePattern))
                    .toList();
        }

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
        List<String> comments = new ArrayList<>();

        BooleanBuilder booleanBuilder = new BooleanBuilder();

        switch (myPageListType) {
            case "posts":
                if (uId != null) {
                booleanBuilder.and(post.writer.uId.eq(uId));
            }
                break;
            case "comments":
                if (uId != null) {
                    QComment comment = QComment.comment;
                    booleanBuilder.and(JPAExpressions.selectOne()
                            .from(comment)
                            .where(comment.post.eq(post)
                                    .and(comment.user.uId.eq(uId))
                                    .and(comment.hidden.eq(false)))
                            .exists());
                }
                break;
            case "likes":
                if (uId != null) {
                    QPostLike postLike = QPostLike.postLike;
                    booleanBuilder.and(JPAExpressions.selectOne()
                            .from(postLike)
                            .where(postLike.post.eq(post)
                                    .and(postLike.user.uId.eq(uId)))
                            .exists());
                }
                break;
            default:
                break;
        }

        query.where(booleanBuilder);
        query.offset(pageable.getOffset())
                .limit(pageable.getPageSize());

        query.orderBy(post.modDate.desc());

        List<Post> resultList = query.fetch();

        long total = from(post)
                .where(booleanBuilder)
                .fetchCount();

        List<PostDTO> dtoList = resultList.stream()
                .map(myPost -> PostDTO.builder()
                        .pId(myPost.getPid())
                        .thumbnailUrl(myPost.getThumbnailUrl())
                        .title(myPost.getTitle())
                        .content(myPost.getContent())
                        .timeAgo(TimeService.calculateTimeAgo(myPost.getRegDate()))
                        .commentCount(myPost.getCommentCount())
                        .communityDTO(myPost.getCategory().getCommunity() != null ? new CommunityDTO(myPost.getCategory().getCommunity()) : null)
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtoList, pageable, total);
    }

    @Override
    public Page<CommentDTO> commentSearchWithAll(String[] types, String keyword, String myPageListType, String uId, Pageable pageable) {

        QComment comment = QComment.comment;
        JPQLQuery<Comment> query = from(comment);

        BooleanBuilder booleanBuilder = new BooleanBuilder();

        booleanBuilder.and(comment.user.uId.eq(uId)); // 이 댓글의 작성자 uId가 매개변수 uId와 같은지 필터링
        booleanBuilder.and(comment.hidden.eq(false)); // 숨겨지지 않은 댓글만

        query.where(booleanBuilder);

        // 정렬은 그대로 유지
        query.orderBy(comment.modDate.desc()); // 최신 댓글 순

        // 페이징 처리 전 총 개수 계산
        long total = query.fetchCount(); // booleanBuilder가 적용된 총 댓글 수

        // 페이징 처리 적용 (offset, limit는 total 계산 후 적용)
        List<Comment> resultList = query.offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch(); // 페이징된 실제 댓글 목록 가져오기


        List<CommentDTO> dtoList = resultList.stream()
                .map(cmt -> CommentDTO.builder()
                        .commentId(cmt.getCoId())
                        .postDTO(cmt.getPost() != null ? new PostDTO(cmt.getPost()) : null)
                        .postId(cmt.getPost() != null ? cmt.getPost().getPid() : null) // NPE 방지
                        .userId(cmt.getUser().getUId()) // 매개변수 uId가 아닌 실제 댓글 작성자의 uId를 DTO에 담기
                        .content(cmt.getContent())
                        .profileUrl(cmt.getUser() != null ? cmt.getUser().getUrl() : null) // NPE 방지
                        .timeAgo(TimeService.calculateTimeAgo(cmt.getRegDate()))
                        .build())
                .collect(Collectors.toList());

        return new PageImpl<>(dtoList, pageable, total);
    }
}
