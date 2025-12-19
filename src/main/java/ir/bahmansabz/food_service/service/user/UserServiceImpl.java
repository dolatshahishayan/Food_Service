package ir.bahmansabz.food_service.service.user;

import ir.bahmansabz.food_service.model.TelegramUser;
import ir.bahmansabz.food_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;

    public TelegramUser findOrCreate(Integer telegramUserId) {

        return userRepository.findById(telegramUserId)
                .orElseGet(() -> {
                    TelegramUser user =
                            new TelegramUser(telegramUserId);
                    return userRepository.save(user);
                });
    }
}
