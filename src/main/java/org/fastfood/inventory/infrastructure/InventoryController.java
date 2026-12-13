package org.fastfood.inventory.infrastructure;

import org.fastfood.inventory.application.GetCriticalStockUseCase;
import org.fastfood.inventory.application.TakeInventoryUseCase;
import org.fastfood.inventory.application.WriteOffExpiredUseCase;
import org.fastfood.inventory.domain.StockBatch;
import org.fastfood.inventory.domain.StockItem;
import org.springframework.boot.Banner;
import org.springframework.ui.Model;
import org.fastfood.inventory.application.ReceiveStockUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// обрабатывает http-запросы и вызывает сценарии использования. входной адаптер
@Controller
public class InventoryController {
    private final ReceiveStockUseCase receiveStockUseCase;
    private final WriteOffExpiredUseCase writeOffExpiredUseCase;
    private final TakeInventoryUseCase takeInventoryUseCase;
    private final GetCriticalStockUseCase getCriticalStockUseCase;

    public InventoryController(ReceiveStockUseCase receiveStockUseCase,
                               WriteOffExpiredUseCase writeOffExpiredUseCase,
                               TakeInventoryUseCase takeInventoryUseCase,
                               GetCriticalStockUseCase getCriticalStockUseCase) {
        this.receiveStockUseCase = receiveStockUseCase;
        this.writeOffExpiredUseCase = writeOffExpiredUseCase;
        this.takeInventoryUseCase = takeInventoryUseCase;
        this.getCriticalStockUseCase = getCriticalStockUseCase;
    }

    @GetMapping("/inventory/tools")
    public String showTools(Model model) {
        List<StockItem> allItems = receiveStockUseCase.getAllItems().stream()
                .filter(item -> item.getAvailableStock(LocalDate.now()) > 0)
                .toList();
        List<StockItem> criticalItems = getCriticalStockUseCase.execute();
        List<Map<String, Object>> expired = new ArrayList<>();
        for (StockItem item : allItems) {
            for (StockBatch batch : item.getBatches()) {
                if (batch.isExpired(LocalDate.now()) && batch.getQuantity() > 0) {
                    expired.add(Map.of(
                            "productId", item.getProductId(),
                            "batchId", batch.getBatchId(),
                            "expiryDate", batch.getExpiryDate(),
                            "quantity", batch.getQuantity()
                    ));
                }
            }
        }
        model.addAttribute("expiredBatches", expired);
        model.addAttribute("allItems", allItems);
        model.addAttribute("criticalItems", criticalItems);
        return "inventory/tools";
    }

    @PostMapping("/inventory/writeoff")
    public String writeOffExpired(Model model) {
        try {
            String message = writeOffExpiredUseCase.execute();
            model.addAttribute("message", message);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/inventory/tools";
    }

    @PostMapping("/inventory/inventory")
    public String takeInventory(
            @RequestParam UUID productId,
            @RequestParam double actualQuantity,
            Model model) {
        try {
            takeInventoryUseCase.execute(productId, actualQuantity);
            model.addAttribute("message", "инвентаризация проведена");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "redirect:/inventory/tools";
    }
}
