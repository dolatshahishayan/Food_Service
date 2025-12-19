package ir.bahmansabz.food_service.service.food;

import ir.bahmansabz.food_service.exception.NoElementFoundException;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.repository.FoodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoodServiceImplTest {

    @Mock
    private FoodRepository foodRepository;

    @InjectMocks
    private FoodServiceImpl foodService;

    private Food food;

    @BeforeEach
    void setUp() {
        food = new Food();
        food.setId(1);
        food.setName("پیتزا");
    }


    @Test
    void findAll_shouldReturnFoodList() {
        when(foodRepository.findAll()).thenReturn(List.of(food));

        List<Food> result = foodService.findAll();

        assertThat(result).hasSize(1);
        verify(foodRepository).findAll();
    }


    @Test
    void save_shouldSaveFood() {
        when(foodRepository.save(food)).thenReturn(food);

        Food saved = foodService.save(food);

        assertThat(saved).isEqualTo(food);
        verify(foodRepository).save(food);
    }


    @Test
    void update_whenFoodExists_shouldUpdateAndSave() {
        Food existing = new Food();
        existing.setId(1);
        existing.setName("قدیمی");

        when(foodRepository.findById(1)).thenReturn(Optional.of(existing));
        when(foodRepository.save(any(Food.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Food updated = foodService.update(food);

        assertThat(updated.getName()).isEqualTo("پیتزا");
        verify(foodRepository).findById(1);
        verify(foodRepository).save(existing);
    }

    @Test
    void update_whenFoodDoesNotExist_shouldThrowException() {
        when(foodRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> foodService.update(food))
                .isInstanceOf(NoElementFoundException.class);

        verify(foodRepository).findById(1);
        verify(foodRepository, never()).save(any());
    }


    @Test
    void delete_shouldCallRepository() {
        foodService.delete(1);

        verify(foodRepository).deleteById(1);
    }


    @Test
    void findById_whenExists_shouldReturnFood() {
        when(foodRepository.findById(1)).thenReturn(Optional.of(food));

        Food result = foodService.findById(1);

        assertThat(result).isEqualTo(food);
        verify(foodRepository).findById(1);
    }

    @Test
    void findById_whenNotExists_shouldThrowException() {
        when(foodRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> foodService.findById(1))
                .isInstanceOf(NoElementFoundException.class);

        verify(foodRepository).findById(1);
    }


    @Test
    void findByName_shouldReturnOptionalFood() {
        when(foodRepository.findByName("پیتزا"))
                .thenReturn(Optional.of(food));

        Optional<Food> result = foodService.findByName("پیتزا");

        assertThat(result).isPresent();
        verify(foodRepository).findByName("پیتزا");
    }


    @Test
    void count_shouldReturnFoodCount() {
        when(foodRepository.count()).thenReturn(3L);

        long count = foodService.count();

        assertThat(count).isEqualTo(3L);
        verify(foodRepository).count();
    }
}
