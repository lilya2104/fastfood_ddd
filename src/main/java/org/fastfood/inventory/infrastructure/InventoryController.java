package org.fastfood.inventory.infrastructure;

import org.springframework.ui.Model;
import org.fastfood.inventory.application.ReceiveStockUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import java.util.UUID;

// обрабатывает http-запросы и вызывает сценарии использования. входной адаптер
@Controller
public class InventoryController {
    private final ReceiveStockUseCase receiveStockUseCase;

    public InventoryController(ReceiveStockUseCase receiveStockUseCase) {
        this.receiveStockUseCase = receiveStockUseCase;
    }

    @GetMapping("/inventory/receive")
    public String showReceiveForm() {
        return "inventory/receive";
    }

    @PostMapping("/inventory/receive")
    public String receiveStock(
            @RequestParam UUID productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            @RequestParam double quantity,
            Model model) {
        try {
            receiveStockUseCase.execute(productId, expiryDate, quantity);
            model.addAttribute("message", "товар принят на складе");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "inventory/receive";
    }
}
