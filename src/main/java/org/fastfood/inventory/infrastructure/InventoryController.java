package org.fastfood.inventory.infrastructure;

import org.fastfood.inventory.application.*;
import org.fastfood.inventory.domain.StockBatch;
import org.fastfood.inventory.domain.StockItem;
import org.springframework.boot.Banner;
import org.springframework.ui.Model;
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
    private final CriticalStockEventJpaRepository criticalStockEventJpaRepository;

    public InventoryController(ReceiveStockUseCase receiveStockUseCase,
                               WriteOffExpiredUseCase writeOffExpiredUseCase,
                               TakeInventoryUseCase takeInventoryUseCase,
                               CriticalStockEventJpaRepository criticalStockEventJpaRepository) {
        this.receiveStockUseCase = receiveStockUseCase;
        this.writeOffExpiredUseCase = writeOffExpiredUseCase;
        this.takeInventoryUseCase = takeInventoryUseCase;
        this.criticalStockEventJpaRepository = criticalStockEventJpaRepository;
    }

    @GetMapping("/inventory/tools")
    public String showTools(Model model) {
        List<StockItem> allItemsRaw = receiveStockUseCase.getAllItems();

        List<StockItem> allItems = allItemsRaw.stream()
                .filter(item -> item.getAvailableStock(LocalDate.now()) > 0)
                .toList();

        List<Map<String, Object>> expired = new ArrayList<>();
        for (StockItem item : allItemsRaw) {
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
        model.addAttribute("criticalEvents", criticalStockEventJpaRepository.findByResolvedFalse());
        return "inventory/tools";
    }

    @PostMapping("/inventory/writeoff")
    public String writeOffExpired(RedirectAttributes redirectAttributes) {
        try {
            String message = writeOffExpiredUseCase.execute();
            redirectAttributes.addFlashAttribute("message", message);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventory/tools";
    }

    @PostMapping("/inventory/inventory")
    public String takeInventory(
            @RequestParam UUID productId,
            @RequestParam double actualQuantity,
            @RequestParam double expectedCurrent,
            RedirectAttributes redirectAttributes) {
        try {
            takeInventoryUseCase.execute(productId, actualQuantity, expectedCurrent);
            redirectAttributes.addFlashAttribute("message", "инвентаризация проведена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventory/tools";
    }
}
