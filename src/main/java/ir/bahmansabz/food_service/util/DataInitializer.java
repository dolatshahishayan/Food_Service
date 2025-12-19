package ir.bahmansabz.food_service.util;

import ir.bahmansabz.food_service.model.Admin;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.service.admin.AdminService;
import ir.bahmansabz.food_service.service.food.FoodService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final FoodService foodService;
    private final AdminService adminService;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        if (foodService.count() == 0) {
            foodService.save(new Food("pizza"));
            foodService.save(new Food("burger"));
            foodService.save(new Food("kebab"));
        }
        if (adminService.count()==0){
            Admin admin=new Admin();
            admin.setFirstName("Shayan");
            admin.setLastName("Dolatshahi");
            admin.setEmail("dowlatshahis1382@gmail.com");
            admin.setPassword(passwordEncoder.encode("1234"));
            adminService.save(admin);
        }
    }

}
