package org.zerock.b01.service;

public interface GameService {
    void importGamesFromJson() throws Exception;
    void updateGameData(String appid);
}
