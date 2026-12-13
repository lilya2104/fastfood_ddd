package org.fastfood.inventory.application;

import jakarta.transaction.Transactional;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// сценарий использования: приемка товара на склад
@Service
public class ReceiveStockUseCase {
    private final StockItemRepository stockItemRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру

    public ReceiveStockUseCase(StockItemRepository stockItemRepository) {
        this.stockItemRepository = stockItemRepository;
    }

    // принять (оприходовать заказ)
    @Transactional
    public void execute(UUID productId, LocalDate expiryDate, double quantity) {
        StockItem stockItem = stockItemRepository.findById(productId)
                .orElseGet(() -> new StockItem(productId));
        stockItem.receiveBatch(expiryDate, quantity);
        // сохранение обновленного агрегата через порт (адаптер сохранит в постгресе)
        stockItemRepository.save(stockItem);
    }

    public List<StockItem> getAllItems() {
        return stockItemRepository.findAll();
    }
}
