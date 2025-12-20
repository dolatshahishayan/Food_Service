package ir.bahmansabz.food_service.service.food;

import ir.bahmansabz.food_service.model.Food;

import java.util.List;
import java.util.Optional;

public interface FoodService {
    List<Food> findAll();

    Food save(Food food);

    Food update(Food food);

    void delete(Integer id);

    Food findById(Integer id);

    Optional<Food> findByName(String name);

    long count();

    void deleteAll();
}
