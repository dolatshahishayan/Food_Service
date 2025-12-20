package ir.bahmansabz.food_service.service.order;

import ir.bahmansabz.food_service.dto.OrderFilter;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.model.TelegramUser;
import ir.bahmansabz.food_service.model.enums.OrderStatus;
import ir.bahmansabz.food_service.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private TelegramUser user;
    private Order order;
    private Food food;

    @BeforeEach
    void setUp() {
        user = new TelegramUser();
        user.setTelegramUserId(1);

        food = new Food();
        food.setName("پیتزا");

        order = new Order();
        order.setUser(user);
        order.setFood(food);
        order.setQuantity(2);
        order.setStatus(OrderStatus.SELECTING_FOOD);
        order.setCreatedAt(LocalDateTime.now());
    }


    @Test
    void findActiveOrder_shouldReturnOrder() {
        when(orderRepository.findByUserAndStatusIn(eq(user), anyList()))
                .thenReturn(Optional.of(order));

        Optional<Order> result = orderService.findActiveOrder(user);

        assertThat(result).isPresent();
    }


    @Test
    void startNewOrder_shouldCreateOrderWithSelectingFoodStatus() {
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        orderService.startNewOrder(user);

        verify(orderRepository).save(argThat(o ->
                o.getUser().equals(user)
                        && o.getStatus() == OrderStatus.SELECTING_FOOD
                        && o.getCreatedAt() != null
        ));
    }


    @Test
    void setFood_shouldSetFoodAndChangeStatus() {
        orderService.setFood(order, food);

        assertThat(order.getFood()).isEqualTo(food);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.SELECTING_QUANTITY);
        verify(orderRepository).save(order);
    }


    @Test
    void setQuantity_shouldSetQtyAndChangeStatus() {
        orderService.setQuantity(order, 3);

        assertThat(order.getQuantity()).isEqualTo(3);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.WAITING_CONFIRMATION);
        verify(orderRepository).save(order);
    }


    @Test
    void confirm_shouldChangeStatusToConfirmed() {
        orderService.confirm(order);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        verify(orderRepository).save(order);
    }


    @Test
    void cancel_shouldChangeStatusToCanceled() {
        orderService.cancel(order);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELED);
        verify(orderRepository).save(order);
    }


    @Test
    void findOrders_shouldReturnPage() {
        Page<Order> page = new PageImpl<>(List.of(order));
        when(orderRepository.findAll(
                any(Specification.class),
                any(Pageable.class)
        )).thenReturn(page);


        Page<Order> result = orderService.findOrders(new OrderFilter(), 0, 10);

        assertThat(result.getContent()).hasSize(1);
    }


    @Test
    void countFoodOrders_shouldReturnCount() {
        when(orderRepository.countByFood_NameAndStatus("پیتزا", OrderStatus.CONFIRMED))
                .thenReturn(7L);

        long count = orderService.countFoodOrders("پیتزا");

        assertThat(count).isEqualTo(7L);
    }


    @Test
    void findAll_shouldReturnPage() {
        Page<Order> page = new PageImpl<>(List.of(order));
        when(orderRepository.findAll(any(Pageable.class)))
                .thenReturn(page);

        Page<Order> result = orderService.findAll(0, 5);

        assertThat(result.getTotalElements()).isEqualTo(1);
    }


    @Test
    void buildStatusMessage_whenNoOrder_shouldReturnEmptyMessage() {
        when(orderRepository.findByUserAndStatusIn(eq(user), anyList()))
                .thenReturn(Optional.empty());

        String message = orderService.buildStatusMessage(user);

        assertThat(message).contains("هیچ سفارشی");
    }

    @Test
    void buildStatusMessage_withFoodAndQuantity() {
        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findByUserAndStatusIn(eq(user), anyList()))
                .thenReturn(Optional.of(order));

        String message = orderService.buildStatusMessage(user);

        assertThat(message)
                .contains("پیتزا")
                .contains("2")
                .contains("CONFIRMED");
    }

    @Test
    void buildStatusMessage_withOnlyFood() {
        order.setQuantity(null);

        when(orderRepository.findByUserAndStatusIn(eq(user), anyList()))
                .thenReturn(Optional.of(order));

        String message = orderService.buildStatusMessage(user);

        assertThat(message)
                .contains("پیتزا")
                .doesNotContain("تعداد");
    }
}
