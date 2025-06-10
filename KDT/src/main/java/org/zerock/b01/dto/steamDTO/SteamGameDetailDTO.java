package org.zerock.b01.dto.steamDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SteamGameDetailDTO {
    private int detailId;
    private String name;
    private String type;
    private int required_age;
    private boolean is_free;
    private String detailed_description;
    private String about_the_game;
    private String short_description;
    private String supported_languages;
    private String header_image;
    private String website;
    private SystemRequirements pc_requirements;
    private SystemRequirements mac_requirements;
    private SystemRequirements linux_requirements;
    private List<String> developers;
    private List<String> publishers;
    private PriceOverview price_overview;
    private List<Integer> packages;
    private Platforms platforms;
    private List<Category> categories;
    private List<Genre> genres;
    private List<Screenshot> screenshots;
    private List<Movie> movies;
    private Recommendations recommendations;
    private Achievements achievements;
    private ReleaseDate release_date;
    private SupportInfo support_info;
    private String background;
    private ContentDescriptors content_descriptors;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SystemRequirements {
        private String minimum;
        private String recommended;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PriceOverview {
        private String currency;
        private int initial;
        private int finalPrice;  // JSON 키는 final 이지만 Java 예약어라 이름 변경
        private int discount_percent;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Platforms {
        private boolean windows;
        private boolean mac;
        private boolean linux;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Category {
        private int id;
        private String description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Genre {
        private String id;
        private String description;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Screenshot {
        private int id;
        private String path_thumbnail;
        private String path_full;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Movie {
        private int id;
        private String name;
        private Webm webm;
        private Mp4 mp4; // ✅ 수정: 객체로 선언
        private boolean highlight;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Webm {
            private String max;

            @JsonProperty("480")
            private String quality480;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Mp4 {
            private String max;

            @JsonProperty("480")
            private String quality480;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Recommendations {
        private int total;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Achievements {
        private int total;
        private List<AchievementHighlight> highlighted;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class AchievementHighlight {
            private String name;
            private String path;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ReleaseDate {
        private boolean coming_soon;
        private String date;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SupportInfo {
        private String url;
        private String email;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ContentDescriptors {
        private boolean use_default;
        private List<String> ids;
        private String notes;  // ✅ 수정: String으로 변경
    }
}


