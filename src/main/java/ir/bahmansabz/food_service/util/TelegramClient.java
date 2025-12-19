package ir.bahmansabz.food_service.util;

import ir.bahmansabz.food_service.dto.UpdateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class TelegramClient {

    @Value("${telegram.bot.token}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();

    public UpdateResponse getUpdates(Integer offset) {
        String url = "https://api.telegram.org/bot" + token +
                "/getUpdates?timeout=30" +
                (offset != null ? "&offset=" + offset : "");
        return restTemplate.getForObject(url, UpdateResponse.class);
    }

    public void sendMessage(Integer chatId, String text) {
        String url = "https://api.telegram.org/bot" + token + "/sendMessage";

        Map<String, Object> body = Map.of(
                "chat_id", chatId,
                "text", text
        );

        restTemplate.postForObject(url, body, String.class);
    }
}
