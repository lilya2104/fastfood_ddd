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

    public TakeInventoryUseCase(StockItemRepository stockItemRepository) {
        this.stockItemRepository = stockItemRepository;
    }

    @Transactional
    public void execute(UUID productId, double actualQuantity) {
        StockItem item = stockItemRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("продукт не найден!"));
        item.takeInventory(actualQuantity, LocalDate.now());
        // сохранение обновленного агрегата через порт (адаптер сохранит в постгресе)
        stockItemRepository.save(item);
    }
}
