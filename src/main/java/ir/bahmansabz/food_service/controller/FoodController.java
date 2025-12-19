package ir.bahmansabz.food_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.bahmansabz.food_service.dto.ResponseMessage;
import ir.bahmansabz.food_service.exception.NoElementFoundException;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.service.food.FoodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/foods")
@RequiredArgsConstructor
@Tag(name = "Foods controller", description = "Controller class for foods")
public class FoodController {

    private final FoodService foodService;

    @PostMapping("/save")
    @Operation(summary = "Save food",description = "Method for saving a new food")
    public ResponseEntity<ResponseMessage> save(@RequestParam String name) {
        Food food=new Food();
        food.setName(name.toLowerCase());
        return ResponseEntity.ok(new ResponseMessage("Food saved with id: "+foodService.save(food).getId()));
    }

    @PutMapping("/update")
    @Operation(summary = "Update food",description = "Method for updating a new food")
    public ResponseEntity<ResponseMessage> update(@RequestParam String name, @RequestParam Integer id) {
        Food food=new Food();
        food.setId(id);
        food.setName(name.toLowerCase());
        return ResponseEntity.ok(new ResponseMessage("Food updated with id: "+foodService.update(food).getId()));
    }

    @GetMapping("/find-by-name")
    @Operation(summary = "Find by name",description = "Find a food by it's name")
    public ResponseEntity<Food> findByName(@RequestParam String name) {
        return ResponseEntity.ok(foodService.findByName(name).orElseThrow(NoElementFoundException::new));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Delete food",description = "Delete a food by id")
    public ResponseEntity<ResponseMessage> delete(@RequestParam Integer id) {
        foodService.delete(id);
        return ResponseEntity.ok(new ResponseMessage("Food deleted successfully"));
    }

}
