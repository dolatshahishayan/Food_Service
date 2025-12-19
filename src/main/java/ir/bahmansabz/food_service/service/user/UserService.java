package ir.bahmansabz.food_service.service.user;

import ir.bahmansabz.food_service.model.TelegramUser;

public interface UserService {
    TelegramUser findOrCreate(Integer telegramUserId);
}
