package org.fastfood.inventory.application;

import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

// сценарий использования: обнаружение критического запаса продуктов
@Service
public class GetCriticalStockUseCase {
    private final StockItemRepository stockItemRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру

    public GetCriticalStockUseCase(StockItemRepository stockItemRepository) {
        this.stockItemRepository = stockItemRepository;
    }

    public List<StockItem> execute() {
        return stockItemRepository.findAll().stream()
                .filter(item -> item.isCritical(LocalDate.now()))
                .toList();
    }
}
