package org.fastfood.purchasing.infrastructure;

import org.fastfood.purchasing.application.AcceptProductsUseCase;
import org.fastfood.purchasing.domain.SupplyOrder;
import org.fastfood.purchasing.domain.SupplyOrderRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// обрабатывает http-запросы и вызывает сценарии использования. входной адаптер
@Controller
public class PurchasingController {
    private final AcceptProductsUseCase acceptProductsUseCase;
    private final SupplyOrderRepository supplyOrderRepository;

    public PurchasingController(AcceptProductsUseCase acceptProductsUseCase, SupplyOrderRepository supplyOrderRepository) {
        this.acceptProductsUseCase = acceptProductsUseCase;
        this.supplyOrderRepository = supplyOrderRepository;
    }

    @GetMapping("/purchasing/create")
    public String showCreateForm() {
        return "purchasing/create";
    }

    @PostMapping("/purchasing/create")
    public String createSupplyOrder(
            @RequestParam UUID productId,
            @RequestParam int quantity,
            Model model) {
        UUID orderId = UUID.randomUUID();
        SupplyOrder supplyOrder = new SupplyOrder(orderId, productId, quantity);
        supplyOrderRepository.save(supplyOrder);

        model.addAttribute("message", "создан черновик заказа с id = " + orderId);
        return "purchasing/create";
    }

    @PostMapping("/purchasing/createsend")
    public String createSendSupplyOrder(
            @RequestParam UUID productId,
            @RequestParam int quantity,
            Model model
    ) {
        UUID orderId = UUID.randomUUID();
        SupplyOrder supplyOrder = new SupplyOrder(orderId, productId, quantity);

        supplyOrder.sendToSupplier();
        supplyOrderRepository.save(supplyOrder);

        model.addAttribute("message", "создан и отправлен поставщику заказ с id = " + orderId);
        return "purchasing/create";
    }

    @GetMapping("/purchasing/list")
    public String listOrders(Model model) {
        List<SupplyOrder> orders = supplyOrderRepository.findAll();
        model.addAttribute("orders", orders);
        return "purchasing/list";
    }

    @PostMapping("/purchasing/send")
    public String sendOrder(@RequestParam UUID orderId) {
        SupplyOrder order = supplyOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("заказ не найден"));
        order.sendToSupplier();
        supplyOrderRepository.save(order);
        return "redirect:/purchasing/list";
    }

    @GetMapping("/purchasing/accept")
    public String showAcceptForm() {
        return "purchasing/accept";
    }

    @PostMapping("/purchasing/accept")
    public String acceptProduct(
            @RequestParam UUID orderId,
            @RequestParam LocalDate expiryDate,
            Model model) {
        try {
            acceptProductsUseCase.execute(orderId, expiryDate);
            model.addAttribute("message", "товар успешно принят, проверьте на складе");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "purchasing/accept";
    }
}
