package org.zerock.b01.dto.steamDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SteamGameDTO {
    private int appid;
    private String name;
    private String developer;
    private String publisher;
    private String score_rank;
    private String owners;
    private int average_forever;
    private int average_2weeks;
    private int median_forever;
    private int median_2weeks;
    private int ccu;
    private int price;
    private int initialprice;
    private int discount;
}