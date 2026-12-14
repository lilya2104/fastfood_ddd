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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
    public String showCreateForm(
            @RequestParam(required = false) UUID productId,
            Model model) {
        model.addAttribute("productId", productId);
        return "purchasing/create";
    }

    @PostMapping("/purchasing/create")
    public String createSupplyOrder(
            @RequestParam UUID productId,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        UUID orderId = UUID.randomUUID();
        SupplyOrder supplyOrder = new SupplyOrder(orderId, productId, quantity);
        supplyOrderRepository.save(supplyOrder);

        redirectAttributes.addFlashAttribute("message", "создан черновик заказа с id = " + orderId);
        return "redirect:/purchasing/create";
    }

    @PostMapping("/purchasing/createsend")
    public String createSendSupplyOrder(
            @RequestParam UUID productId,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        UUID orderId = UUID.randomUUID();
        SupplyOrder supplyOrder = new SupplyOrder(orderId, productId, quantity);

        supplyOrder.sendToSupplier();
        supplyOrderRepository.save(supplyOrder);

        redirectAttributes.addFlashAttribute("message", "создан и отправлен поставщику заказ с id = " + orderId);
        return "redirect:/purchasing/create";
    }

    @GetMapping("/purchasing/list")
    public String listOrders(Model model) {
        List<SupplyOrder> orders = supplyOrderRepository.findAll();
        model.addAttribute("orders", orders);
        return "purchasing/list";
    }

    @GetMapping("/purchasing/supplier")
    public String supplierList(Model model) {
        List<SupplyOrder> allOrders = supplyOrderRepository.findAll();
        List<SupplyOrder> filtered = allOrders.stream()
                .filter(o -> o.getStatus() != SupplyOrder.OrderStatus.CREATED)
                .collect(Collectors.toList());
        model.addAttribute("orders", filtered);
        return "purchasing/supplier";
    }

    @PostMapping("/purchasing/action")
    public String handleAction(@RequestParam UUID orderId,
                               @RequestParam String action,
                               @RequestParam String redirectTo,
                               RedirectAttributes redirectAttributes) {
        SupplyOrder order = supplyOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("заказ не найден!"));
        try {
            switch (action) {
                case "send" -> order.sendToSupplier();
                case "confirm" -> order.confirmBySupplier();
                case "reject" -> order.rejectBySupplier();
                case "dispatch" -> order.dispatch();
                case "arrive" -> order.arrive();
                case "check" -> order.checkProducts();
                case "rejectProducts" -> order.rejectProducts();
                default -> throw new IllegalArgumentException("неизвестное действие");
            }
            supplyOrderRepository.save(order);
            redirectAttributes.addFlashAttribute("message", "статус изменен на: " + order.getStatus());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + redirectTo;
    }

    @GetMapping("/purchasing/accept")
    public String showAcceptForm() {
        return "purchasing/accept";
    }

    @PostMapping("/purchasing/accept")
    public String acceptProduct(
            @RequestParam UUID orderId,
            @RequestParam LocalDate expiryDate,
            RedirectAttributes redirectAttributes) {
        try {
            acceptProductsUseCase.execute(orderId, expiryDate);
            redirectAttributes.addFlashAttribute("message", "товар успешно принят, проверьте на складе");
            return "redirect:/purchasing/list";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/purchasing/accept?orderId=" + orderId;
        }
    }
}
