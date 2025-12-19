package ir.bahmansabz.food_service.repository;

import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.model.TelegramUser;
import ir.bahmansabz.food_service.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer>, JpaSpecificationExecutor<Order> {
    Optional<Order> findByUserAndStatusIn(
            TelegramUser user,
            List<OrderStatus> statuses
    );
    long countByFood_NameAndStatus(String foodName, OrderStatus status);
}
