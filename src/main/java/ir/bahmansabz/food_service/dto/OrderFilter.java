package ir.bahmansabz.food_service.dto;

import ir.bahmansabz.food_service.model.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderFilter {
    private Integer telegramUserId;
    private LocalDateTime from;
    private LocalDateTime to;
    private OrderStatus status;
}
