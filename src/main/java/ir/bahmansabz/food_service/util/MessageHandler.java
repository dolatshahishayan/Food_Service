package ir.bahmansabz.food_service.util;

import ir.bahmansabz.food_service.dto.Update;
import ir.bahmansabz.food_service.model.Food;
import ir.bahmansabz.food_service.model.Order;
import ir.bahmansabz.food_service.model.TelegramUser;
import ir.bahmansabz.food_service.model.enums.OrderStatus;
import ir.bahmansabz.food_service.service.food.FoodService;
import ir.bahmansabz.food_service.service.order.OrderService;
import ir.bahmansabz.food_service.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MessageHandler {

    private final TelegramClient telegram;
    private final FoodService foodService;
    private final OrderService orderService;
    private final UserService userService;

    public void handle(Update update) {

        if (update.getMessage() == null ||
                update.getMessage().getText() == null)
            return;

        String text = update.getMessage().getText().trim();
        Integer chatId = update.getMessage().getChat().getId();
        Integer telegramUserId = update.getMessage().getFrom().getId();

        TelegramUser user = userService.findOrCreate(telegramUserId);
        Optional<Order> activeOrderOpt = orderService.findActiveOrder(user);

        if (text.equals("/start")) {
            showMenu(chatId);
            orderService.startNewOrder(user);
            return;
        }

        if (text.equals("/status")) {
            telegram.sendMessage(chatId,
                    orderService.buildStatusMessage(user));
            return;
        }

        if (text.equalsIgnoreCase("cancel") ||
                text.equalsIgnoreCase("no")) {

            activeOrderOpt.ifPresent(orderService::cancel);
            telegram.sendMessage(chatId, "❌ سفارش لغو شد");
            return;
        }

        if (activeOrderOpt.isEmpty()) {
            telegram.sendMessage(chatId,
                    "برای شروع سفارش /start را بزنید");
            return;
        }

        Order order = activeOrderOpt.get();

        if (order.getStatus() == OrderStatus.SELECTING_FOOD) {
            String foodName = text.substring(6).trim();
            Optional<Food> foodOpt = foodService.findByName(foodName.toLowerCase());

            if (foodOpt.isEmpty()) {
                telegram.sendMessage(chatId,
                        "❌ غذای نامعتبر. دوباره انتخاب کنید");
                return;
            }

            orderService.setFood(order, foodOpt.get());
            telegram.sendMessage(chatId,
                    "🍽 تعداد را وارد کنید");
            return;
        }

        if (order.getStatus() == OrderStatus.SELECTING_QUANTITY) {

            if (!text.matches("\\d+")) {
                telegram.sendMessage(chatId,
                        "❌ تعداد معتبر وارد کنید");
                return;
            }

            orderService.setQuantity(order,
                    Integer.parseInt(text));

            telegram.sendMessage(chatId,
                    String.format(
                            "🧾 سفارش شما:\n%s × %d\n\nتأیید؟ (yes / no)",
                            order.getFood().getName(),
                            order.getQuantity()
                    ));
            return;
        }

        if (order.getStatus() == OrderStatus.WAITING_CONFIRMATION) {

            if (text.equalsIgnoreCase("yes")) {
                orderService.confirm(order);
                telegram.sendMessage(chatId,
                        "✅ سفارش ثبت شد");
                return;
            }

            telegram.sendMessage(chatId,
                    "برای تأیید yes یا برای لغو no بفرستید");
        }
    }

    private void showMenu(Integer chatId) {
        String menu = foodService.findAll()
                .stream()
                .map(f -> "🍽 " + f.getName())
                .collect(Collectors.joining("\n"));

        telegram.sendMessage(chatId,
                "📋 منو:\n" + menu +
                        "\n\nبرای سفارش:\norder FOOD_NAME");
    }
}
