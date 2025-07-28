package org.zerock.b01.dto;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.zerock.b01.domain.Game;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GameDTO {

    @SerializedName("appid")
    private String appid;

    @SerializedName("name")
    private String name;

    @SerializedName("demo")
    private String demo;

    @SerializedName("thumbnail_url")
    private String thumbnailUrl;

    @SerializedName("game_url")
    private String gameUrl;

    @SerializedName("rating")
    private String rating;

    @SerializedName("review_score")
    private String reviewScore;

    @SerializedName("review_count")
    private String reviewCount;

    @SerializedName("price")
    private String price;

    @SerializedName("original_price")
    private String originalPrice;

    @SerializedName("discount")
    private String discount;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("mod_date")
    private String modDate;

    @SerializedName("reg_date")
    private String regDate;

    @SerializedName("developer")
    private String developer;

    @SerializedName("korean_support")
    private boolean koreanSupport;

    @SerializedName("tags")
    private Set<String> tags;  // 태그는 문자열 세트로 (엔티티 변환 시 Tag 객체로 매핑 가능)

    public GameDTO(Game game) {
    }
}
