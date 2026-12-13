package org.fastfood.orders.infrastructure;

import org.springframework.ui.Model;
import org.fastfood.orders.application.OrderUseCase;
import org.fastfood.orders.domain.CustomerOrder;
import org.fastfood.orders.domain.CustomerOrderRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

// обрабатывает http-запросы и вызывает сценарии использования. входной адаптер
@Controller
public class OrdersController {
    private final OrderUseCase orderUseCase;
    private final CustomerOrderRepository customerOrderRepository;

    public OrdersController(OrderUseCase orderUseCase, CustomerOrderRepository customerOrderRepository) {
        this.orderUseCase = orderUseCase;
        this.customerOrderRepository = customerOrderRepository;
    }

    @GetMapping("/orders/new")
    public String showNewOrderForm() {
        return "orders/new";
    }

    @PostMapping("/orders/create")
    public String createOrder() {
        UUID orderId = UUID.randomUUID();
        orderUseCase.createOrder(orderId);
        return "redirect:/orders/edit/" + orderId;
    }

    @GetMapping("/orders/edit/{orderId}")
    public String showOrderEditForm(
            @PathVariable UUID orderId,
            Model model) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("заказ не найден!"));
        model.addAttribute("order", order);
        return "orders/edit";
    }

    @PostMapping("/orders/additem")
    public String addItem(
            @RequestParam UUID orderId,
            @RequestParam String name,
            @RequestParam double price,
            Model model) {
        try {
            orderUseCase.addItem(orderId, name, price);
            model.addAttribute("message", "блюдо добавлено в заказ");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/orders/edit/" + orderId;
    }

    @PostMapping("/orders/removeitem")
    public String removeItem(
            @RequestParam UUID orderId,
            @RequestParam UUID itemId,
            Model model) {
        try {
            orderUseCase.removeItem(orderId, itemId);
            model.addAttribute("message", "позиция удалена");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/orders/edit/" + orderId;
    }

    @GetMapping("/orders/board")
    public String showBoard(Model model) {
        List<CustomerOrder> orders = customerOrderRepository.findAll();
        model.addAttribute("orders", orders);
        return "orders/board";
    }

    @PostMapping("/orders/changestatus")
    public String changeStatus(@RequestParam UUID orderId,
                               @RequestParam String action,
                               Model model) {
        try {
            switch (action) {
                case "place" -> {
                    orderUseCase.placeOrder(orderId);
                    return "redirect:/orders/edit/" + orderId;
                }
                case "cook" -> orderUseCase.startCooking(orderId);
                case "ready" -> orderUseCase.readyOrder(orderId);
                case "complete" -> orderUseCase.completeOrder(orderId);
                case "cancel" -> orderUseCase.cancelOrder(orderId);
            }
            model.addAttribute("message", "статус изменен для заказа " + orderId);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/orders/board";
    }

    @PostMapping("/orders/mark-item-prepared")
    public String markItemPrepared(@RequestParam UUID orderId, @RequestParam UUID itemId, Model model) {
        try {
            orderUseCase.markItemPrepared(orderId, itemId);
            model.addAttribute("message", "блюдо готово!");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/orders/board";
    }
}
