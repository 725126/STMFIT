package org.zerock.b01.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalendarDTO {
    private String appid;
    private String name;
    private String thumbnailUrl;
    private String gameUrl;
    private String releaseDate;
    private String price;
    private String discount;
}
