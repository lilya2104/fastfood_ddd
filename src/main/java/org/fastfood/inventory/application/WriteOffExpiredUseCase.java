package org.fastfood.inventory.application;

import jakarta.transaction.Transactional;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// сценарий использования: списание просрочки
@Service
public class WriteOffExpiredUseCase {
    private final StockItemRepository stockItemRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру
    private final CriticalStockEventService criticalStockEventService;

    public WriteOffExpiredUseCase(StockItemRepository stockItemRepository, CriticalStockEventService criticalStockEventService) {
        this.stockItemRepository = stockItemRepository;
        this.criticalStockEventService = criticalStockEventService;
    }

    @Transactional
    public String execute() {
        List<StockItem> allItems = stockItemRepository.findAll();
        List<String> report = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (StockItem item : allItems) {
            boolean wasCritical = item.isCritical(today);
            double before = item.getTotalQuantity();
            item.writeOffExpired(today);
            double after = item.getTotalQuantity();

            double writtenOff = before - after;
            if (writtenOff > 0) {
                report.add("продукт " + item.getProductId() + ": списано " + writtenOff + " единиц");
                // сохранение обновленного агрегата через порт (адаптер сохранит в постгресе)
                stockItemRepository.save(item);

                // для проверки нужно ли создать событие о критическом запасе продукта
                boolean nowCritical = item.isCritical(today);
                criticalStockEventService.updateCriticalStockState(
                        item.getProductId(), wasCritical, nowCritical, item.getAvailableStock(today));
            }
        }
        if (report.isEmpty()) {
            return "просроченных партий не найдено";
        }
        return "списано: " + String.join(", ", report);
    }
}
