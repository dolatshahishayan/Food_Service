package ir.bahmansabz.food_service.service.food;

import ir.bahmansabz.food_service.exception.DuplicateInfoException;
import ir.bahmansabz.food_service.exception.NoElementFoundException;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class FoodServiceImpl implements FoodService {
    private final FoodRepository foodRepository;

    @Override
    public List<Food> findAll() {
        return foodRepository.findAll();
    }

    @Override
    public Food save(Food food) {
        Optional<Food> byName = findByName(food.getName());
        if (byName.isPresent()) {
            throw new DuplicateInfoException();
        }
        return foodRepository.save(food);
    }

    @Override
    public Food update(Food food) {
        Optional<Food> byId = foodRepository.findById(food.getId());
        if (byId.isPresent()) {
            Food foodById = byId.get();
            if (foodById.getName().equals(food.getName())) {
                throw new DuplicateInfoException();
            }
            foodById.setName(food.getName());
            return foodRepository.save(foodById);
        }
        throw new NoElementFoundException();
    }

    @Override
    public void delete(Integer id) {
        foodRepository.deleteById(id);
    }

    @Override
    public Food findById(Integer id) {
        return foodRepository.findById(id).orElseThrow(NoElementFoundException::new);
    }

    @Override
    public Optional<Food> findByName(String name) {
        return foodRepository.findByName(name);
    }

    @Override
    public long count() {
        return foodRepository.count();
    }

    @Override
    public void deleteAll() {
        foodRepository.deleteAll();
    }
}
