package ir.bahmansabz.food_service.util;

import ir.bahmansabz.food_service.dto.OrderFilter;
import ir.bahmansabz.food_service.model.Order;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    public static Specification<Order> filter(OrderFilter filter) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getTelegramUserId() != null) {
                predicates.add(
                        cb.equal(
                                root.get("user")
                                        .get("telegramUserId"),
                                filter.getTelegramUserId()
                        )
                );
            }

            if (filter.getFrom() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("createdAt"),
                                filter.getFrom()
                        )
                );
            }

            if (filter.getTo() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("createdAt"),
                                filter.getTo()
                        )
                );
            }

            if (filter.getStatus() != null) {
                predicates.add(
                        cb.equal(
                                root.get("status"),
                                filter.getStatus()
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
