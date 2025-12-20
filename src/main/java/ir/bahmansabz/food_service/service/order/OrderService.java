package ir.bahmansabz.food_service.service.order;

import ir.bahmansabz.food_service.dto.OrderFilter;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.model.TelegramUser;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Optional<Order> findActiveOrder(TelegramUser user);

    void startNewOrder(TelegramUser user);

    void setFood(Order order, Food food);

    void setQuantity(Order order, int qty);

    void confirm(Order order);

    void cancel(Order order);

    String buildStatusMessage(TelegramUser user);

    Page<Order> findOrders(OrderFilter filter,int page,int size);

    Page<Order> findAll(int page,int size);

    long countFoodOrders(String foodName);

    void deleteAll();

    void save(Order order);
}
