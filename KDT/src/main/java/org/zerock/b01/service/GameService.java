package org.zerock.b01.service;

import org.zerock.b01.dto.GameDTO;

import java.util.List;

public interface GameService {
    void importGamesFromJson() throws Exception;
    void updateGameData(String appid);
    List<GameDTO> getGameDTOsForMonth();
    List<GameDTO> getGameDTOsForPopular();
    List<GameDTO> getGameDTOsByGenre(List<String> genre);
    List<GameDTO> getGameDTOsForGenreWithRatingAll(List<String> tag);
}
