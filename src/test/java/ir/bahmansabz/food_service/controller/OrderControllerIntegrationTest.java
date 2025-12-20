package ir.bahmansabz.food_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.bahmansabz.food_service.dto.OrderFilter;
import ir.bahmansabz.food_service.model.Admin;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.model.enums.OrderStatus;
import ir.bahmansabz.food_service.service.admin.AdminService;
import ir.bahmansabz.food_service.service.food.FoodService;
import ir.bahmansabz.food_service.service.order.OrderService;
import ir.bahmansabz.food_service.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderService orderService;

    @Autowired
    private FoodService foodService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserDetailsService userDetailsService;

    private String adminToken;

    @BeforeEach
    void setup() {
        orderService.deleteAll();
        foodService.deleteAll();
        adminService.deleteAll();

        Admin admin = new Admin();
        admin.setEmail("admin@test.com");
        adminService.save(admin);

        UserDetails userDetails =userDetailsService.loadUserByUsername(admin.getEmail());
        adminToken = jwtUtil.generateToken(userDetails);

        Food pizza = new Food();
        pizza.setName("pizza");
        foodService.save(pizza);

        Order order = new Order();
        order.setFood(pizza);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(LocalDateTime.now());
        orderService.save(order);
    }

    @Test
    void findAllOrders_shouldReturnPage() throws Exception {
        mockMvc.perform(get("/api/admin/orders/find-all-orders")
                        .param("page", "0")
                        .param("size", "10")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1));
    }
    @Test
    void countFoodOrders_shouldReturnCount() throws Exception {
        mockMvc.perform(get("/api/admin/orders/food-count")
                        .param("foodName", "pizza")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
    }


    @Test
    void searchOrders_shouldReturnFilteredOrders() throws Exception {
        OrderFilter filter = new OrderFilter();
        filter.setStatus(OrderStatus.CONFIRMED);

        mockMvc.perform(post("/api/admin/orders/search-orders")
                        .param("page", "0")
                        .param("size", "10")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(filter)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].status").value(OrderStatus.CONFIRMED.name()));
    }
}
