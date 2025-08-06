package org.zerock.b01.service;

import org.zerock.b01.dto.PointRankDTO;

import java.util.List;

public interface PointService {
    List<PointRankDTO> getDTOs();
    String oddPoint(String uId, String betAmount, String point);
    Boolean moneyCheck(String uId, String betAmount);
}
