package org.zerock.b01.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Game extends BaseEntity{

    @Id
    private String appid;  // JSON의 "appid" 키에 맞춤

    private String name;

    private String demo; // 데모 여부

    private String thumbnailUrl;

    private String gameUrl;

    private String rating;

    private String reviewScore;

    private String reviewCount;

    private String price;            // 예: "₩ 3,400"
    private String discount;         // 예: "-15%"
    private String originalPrice;

    private String releaseDate;

    private boolean koreanSupport;   // JSON의 korean_support

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "game_developer",
            joinColumns = @JoinColumn(name = "game_app_id"),
            inverseJoinColumns = @JoinColumn(name = "developer_id")
    )
    @JsonIgnoreProperties("games")
    private Set<Developer> developers = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "game_tag",
            joinColumns = @JoinColumn(name = "game_appid"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @JsonIgnoreProperties("games")
    private Set<Tag> tags = new HashSet<>();

    public boolean isDemo() {
        return Boolean.parseBoolean(this.demo);
    }
}
