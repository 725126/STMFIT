package org.zerock.b01.service;

import org.zerock.b01.domain.Game;
import org.zerock.b01.dto.steamDTO.SteamGameDTO;
import org.zerock.b01.dto.steamDTO.SteamGameDetailDTO;

import java.util.List;

public interface SteamSpyService {
    String getGamesByTagForPopular(String tag);
    void parseAndPrintGames(String json);
    List<SteamGameDTO> viewTop100In2Weeks();
    List<SteamGameDTO> getTop100Forever();
    List<SteamGameDTO> getTop100Owned();
    List<SteamGameDTO> getGamesByTag(String tag);
    SteamGameDTO getGameDetail(String gameid);
    SteamGameDetailDTO getGameDetailStore(String gameid);
    //Game detailToEntity(SteamGameDetailDTO dto);
}
