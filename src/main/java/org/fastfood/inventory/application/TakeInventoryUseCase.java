package org.fastfood.inventory.application;

import jakarta.transaction.Transactional;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.UUID;

// сценарий использования: инвертаризация
@Service
public class TakeInventoryUseCase {
    private final StockItemRepository stockItemRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру
    private final CriticalStockEventService criticalStockEventService;

    public TakeInventoryUseCase(StockItemRepository stockItemRepository, CriticalStockEventService criticalStockEventService) {
        this.stockItemRepository = stockItemRepository;
        this.criticalStockEventService = criticalStockEventService;
    }

    @Transactional
    public void execute(UUID productId, double actualQuantity, double expectedCurrent) {
        StockItem item = stockItemRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("продукт не найден!"));

        LocalDate today = LocalDate.now();
        boolean wasCritical = item.isCritical(today);

        item.takeInventory(actualQuantity, expectedCurrent, LocalDate.now());
        // сохранение обновленного агрегата через порт (адаптер сохранит в постгресе)
        stockItemRepository.save(item);

        // для проверки нужно ли создать событие о критическом запасе продукта
        boolean nowCritical = item.isCritical(today);
        criticalStockEventService.updateCriticalStockState(
                item.getProductId(), wasCritical, nowCritical, item.getAvailableStock(today));
    }
}
