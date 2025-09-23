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

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<GameDeveloper> developers = new HashSet<>();


    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<GameTag> tags = new HashSet<>();

    public boolean isDemo() {
        return Boolean.parseBoolean(this.demo);
    }
}
