package ir.bahmansabz.food_service.service.order;

import ir.bahmansabz.food_service.dto.OrderFilter;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.model.TelegramUser;
import ir.bahmansabz.food_service.repository.OrderRepository;
import ir.bahmansabz.food_service.util.OrderSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static ir.bahmansabz.food_service.model.enums.OrderStatus.*;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;

    @Override
    public Optional<Order> findActiveOrder(TelegramUser user) {
        return orderRepository.findByUserAndStatusIn(
                user,
                List.of(
                        SELECTING_FOOD,
                        SELECTING_QUANTITY,
                        WAITING_CONFIRMATION
                )
        );
    }

    @Override
    public void startNewOrder(TelegramUser user) {
        Order order = new Order();
        order.setUser(user);
        order.setStatus(SELECTING_FOOD);
        order.setCreatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Override
    public void setFood(Order order, Food food) {
        order.setFood(food);
        order.setStatus(SELECTING_QUANTITY);
        orderRepository.save(order);
    }

    @Override
    public void setQuantity(Order order, int qty) {
        order.setQuantity(qty);
        order.setStatus(WAITING_CONFIRMATION);
        orderRepository.save(order);
    }

    @Override
    public void confirm(Order order) {
        order.setStatus(CONFIRMED);
        orderRepository.save(order);
    }

    @Override
    public void cancel(Order order) {
        order.setStatus(CANCELED);
        orderRepository.save(order);
    }

    @Override
    public Page<Order> findOrders(OrderFilter filter, int page, int size) {
        return orderRepository.findAll(
                OrderSpecification.filter(filter), PageRequest.of(page, size)
        );
    }

    @Override
    public long countFoodOrders(String foodName) {
        return orderRepository.countByFood_NameAndStatus(
                foodName,
                CONFIRMED
        );
    }

    @Override
    public void deleteAll() {
        orderRepository.deleteAll();
    }

    @Override
    public void save(Order order) {
        orderRepository.save(order);
    }


    @Override
    public Page<Order> findAll(int page, int size) {
        return orderRepository.findAll(PageRequest.of(page, size));
    }

    @Override
    public String buildStatusMessage(TelegramUser user) {

        Optional<Order> activeOrderOpt =
                orderRepository.findByUserAndStatusIn(
                        user,
                        List.of(
                                SELECTING_FOOD,
                                SELECTING_QUANTITY,
                                WAITING_CONFIRMATION,
                                CONFIRMED
                        )
                );

        if (activeOrderOpt.isEmpty()) {
            return "📭 هیچ سفارشی برای شما ثبت نشده است";
        }

        Order order = activeOrderOpt.get();

        StringBuilder sb = new StringBuilder("📦 وضعیت سفارش:\n");

        if (order.getFood() != null) {
            sb.append("🍽 غذا: ")
                    .append(order.getFood().getName())
                    .append("\n");
        }

        if (order.getQuantity() != null) {
            sb.append("🔢 تعداد: ")
                    .append(order.getQuantity())
                    .append("\n");
        }

        sb.append("📌 وضعیت: ")
                .append(order.getStatus().name());

        return sb.toString();
    }
}
