package org.zerock.b01.service;

import org.zerock.b01.domain.Community;
import org.zerock.b01.dto.GameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDTO;

import java.util.List;

public interface GameService {
    void importGamesFromJson() throws Exception;
    void updateGameData(String appid, boolean auto);
    List<GameDTO> getGameDTOsForMonth();
    List<GameDTO> getGameDTOsForPopular();
    List<GameDTO> getGameListTop100(List<SteamGameDTO> forGameIds);
    List<GameDTO> getGameDTOsByGenre(List<String> genre);
    List<GameDTO> getGameDTOsForGenreWithRatingAll(List<String> tag);
    List<Community> findGameDTOs();
}
