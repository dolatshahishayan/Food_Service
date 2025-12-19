package ir.bahmansabz.food_service.service;

import ir.bahmansabz.food_service.dto.Update;
import ir.bahmansabz.food_service.dto.UpdateResponse;
import ir.bahmansabz.food_service.util.MessageHandler;
import ir.bahmansabz.food_service.util.TelegramClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelegramPollingService {

    private final TelegramClient telegramClient;
    private final MessageHandler messageHandler;

    private Integer lastUpdateId = 0;

    @Scheduled(fixedDelay = 2000)
    public void poll() {
        UpdateResponse response =
                telegramClient.getUpdates(lastUpdateId + 1);

        if (response == null || response.getResult() == null) return;

        for (Update update : response.getResult()) {
            lastUpdateId = update.getUpdate_id();
            messageHandler.handle(update);
        }
    }
}
