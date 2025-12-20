package ir.bahmansabz.food_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.bahmansabz.food_service.dto.OrderFilter;
import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.service.order.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@Tag(name = "Orders controller", description = "Controller class for orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/search-orders")
    @Operation(summary = "Search orders", description = "Search among orders with filters")
    public ResponseEntity<Page<Order>> searchOrders(@RequestBody OrderFilter orderFilter, @RequestParam int page, @RequestParam int size) {
        return ResponseEntity.ok(orderService.findOrders(orderFilter, page, size));
    }

    @GetMapping("/find-all-orders")
    @Operation(summary = "Find orders",description = "Find all orders")
    private ResponseEntity<Page<Order>> findAllOrders(@RequestParam int page, @RequestParam int size) {
        return ResponseEntity.ok(orderService.findAll(page, size));
    }

    @GetMapping("/food-count")
    @Operation(summary = "Food count",description = "Counts how many times a food has been ordered")
    public ResponseEntity<Long> countFoodOrders(@RequestParam String foodName) {
        return ResponseEntity.ok(orderService.countFoodOrders(foodName));
    }
}
