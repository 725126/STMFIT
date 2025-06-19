package org.zerock.b01.dto.steamDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SteamReviewDTO {
    @JsonProperty("query_summary")
    private QuerySummary querySummary;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QuerySummary {
        @JsonProperty("review_score_desc")
        private String reviewScoreDesc;

        @JsonProperty("review_score")
        private String reviewScore;

        @JsonProperty("review_count")
        private String reviewCount;
    }
}
