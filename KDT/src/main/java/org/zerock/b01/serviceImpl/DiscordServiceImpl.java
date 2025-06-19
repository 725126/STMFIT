package org.zerock.b01.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.zerock.b01.service.DiscordService;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DiscordServiceImpl implements DiscordService {
    @Value("${discord.bot.token}")
    private String botToken;

    @Value("${discord.guild.id}")  // 스팀핏용 디스코드 서버의 guild ID
    private String guildId;

    private final RestTemplate restTemplate;

    @Override
    public String createChannelAndInvite(String communityName) {
        // 1. 채널 생성
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bot " + botToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> channelReq = new HashMap<>();
        channelReq.put("name", communityName.toLowerCase().replace(" ", "-"));
        channelReq.put("type", 0); // 0 = 텍스트 채널

        HttpEntity<Map<String, Object>> channelEntity = new HttpEntity<>(channelReq, headers);
        ResponseEntity<Map> channelResponse = restTemplate.postForEntity(
                "https://discord.com/api/v10/guilds/" + guildId + "/channels", channelEntity, Map.class);

        String channelId = channelResponse.getBody().get("id").toString();

        // 2. 초대링크 생성
        Map<String, Object> inviteReq = Map.of("max_age", 86400); // 초대 유효기간: 1일
        HttpEntity<Map<String, Object>> inviteEntity = new HttpEntity<>(inviteReq, headers);
        ResponseEntity<Map> inviteResponse = restTemplate.postForEntity(
                "https://discord.com/api/v10/channels/" + channelId + "/invites", inviteEntity, Map.class);

        String inviteCode = inviteResponse.getBody().get("code").toString();
        return "https://discord.gg/" + inviteCode;
    }
}
