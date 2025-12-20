package ir.bahmansabz.food_service.service.user;

import ir.bahmansabz.food_service.model.TelegramUser;
import ir.bahmansabz.food_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void findOrCreate_whenUserExists_shouldReturnExistingUser() {
        Integer telegramUserId = 12345;
        TelegramUser existingUser = new TelegramUser(telegramUserId);

        when(userRepository.findById(telegramUserId))
                .thenReturn(Optional.of(existingUser));

        TelegramUser result = userService.findOrCreate(telegramUserId);

        assertThat(result).isEqualTo(existingUser);
        verify(userRepository).findById(telegramUserId);
        verify(userRepository, never()).save(any());
    }

    @Test
    void findOrCreate_whenUserDoesNotExist_shouldCreateAndSaveUser() {
        Integer telegramUserId = 67890;

        when(userRepository.findById(telegramUserId))
                .thenReturn(Optional.empty());

        when(userRepository.save(any(TelegramUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TelegramUser result = userService.findOrCreate(telegramUserId);

        assertThat(result).isNotNull();
        assertThat(result.getTelegramUserId()).isEqualTo(telegramUserId);

        verify(userRepository).findById(telegramUserId);
        verify(userRepository).save(any(TelegramUser.class));
    }
}
