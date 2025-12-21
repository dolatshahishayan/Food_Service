package ir.bahmansabz.food_service.controller;

import ir.bahmansabz.food_service.model.Admin;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.service.admin.AdminService;
import ir.bahmansabz.food_service.service.food.FoodService;
import ir.bahmansabz.food_service.service.order.OrderService;
import ir.bahmansabz.food_service.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class FoodControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OrderService orderService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private FoodService foodService;

    private String adminToken;
    private Food savedFood;

    @BeforeEach
    void setup() {
        orderService.deleteAll();
        foodService.deleteAll();
        adminService.deleteAll();

        Admin admin = new Admin();
        admin.setEmail("admin@test.com");
        admin.setPassword(passwordEncoder.encode("test"));
        adminService.save(admin);

        UserDetails adminDetails =
                userDetailsService.loadUserByUsername(admin.getEmail());
        adminToken = jwtUtil.generateToken(adminDetails);

        Food food = new Food();
        food.setName("pizza");
        savedFood = foodService.save(food);
    }



    @Test
    void saveFood_shouldReturnSuccessMessage() throws Exception {
        mockMvc.perform(post("/api/admin/foods/save")
                        .param("name", "burger")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString("Food saved with id")));
    }


    @Test
    void updateFood_shouldReturnUpdatedMessage() throws Exception {
        mockMvc.perform(put("/api/admin/foods/update")
                        .param("id", savedFood.getId().toString())
                        .param("name", "updatedPizza")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Food updated with id: " + savedFood.getId()));
    }


    @Test
    void findByName_shouldReturnFood() throws Exception {
        mockMvc.perform(get("/api/admin/foods/find-by-name")
                        .param("name", "pizza")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("pizza"));
    }


    @Test
    void deleteFood_shouldReturnSuccessMessage() throws Exception {
        Food food = new Food();
        food.setName("tempTest");
        Food tempFood = foodService.save(food);

        mockMvc.perform(delete("/api/admin/foods/delete")
                        .param("id", tempFood.getId().toString())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Food deleted successfully"));
    }
}
