package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.Set;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageRequestDTO {

    @Builder.Default
    private int page = 1;

    @Builder.Default
    private int size = 10;

    private String type; //검색의 종류
    private String keyword;

    //user
    private String uId;

    //myPage
    private String myPageListType;

    //game
    private String sort;
    private String status;
    private boolean communityCheck;

    private String appId;
    private String gameName;
    private String demo;
    private String thumbnailUrl;
    private String gameUrl;
    private String rating;
    private String reviewScore;
    private String reviewCount;
    private String price;
    private String originalPrice;
    private String discount;
    private String releaseDate;
    private String modDate;
    private String regDate;
    private String developer;
    private boolean koreanSupport;
    private Set<String> tags;

    public String[] getTypes() {
        if (type == null || type.isEmpty()) {
            return null;
        }
        return type.split("");
    }

    // 기존 방식 (1-based 대응용)
    public Pageable getPageable(String... props) {
        int safePage = Math.max(this.page - 1, 0);
        return Sort.by(props).isEmpty() ?
                PageRequest.of(safePage, this.size) :
                PageRequest.of(safePage, this.size, Sort.by(props).descending());
    }

    // 새로 추가: 0-based 방식 대응용
    public Pageable getBase0Pageable(String... props) {
        return Sort.by(props).isEmpty() ?
                PageRequest.of(this.page, this.size) :
                PageRequest.of(this.page, this.size, Sort.by(props).descending());
    }

    private String link;

    public String getLink() {
        if (link == null) {
            StringBuilder builder = new StringBuilder();
            builder.append("page=" + this.page);
            builder.append("&size=" + this.size);

            if (type != null && type.length() > 0) {
                builder.append("&type=" + type);
            }

            if (keyword != null) {
                try {
                    builder.append("&keyword=" + URLEncoder.encode(keyword, "UTF-8"));
                } catch (UnsupportedEncodingException e) {

                }
            }

            link = builder.toString();
        }
        return link;
    }

    public int getSafePage() {
        return page < 0 ? 0 : page;
    }
}
