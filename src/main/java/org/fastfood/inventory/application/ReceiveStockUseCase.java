package org.fastfood.inventory.application;

import jakarta.transaction.Transactional;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.fastfood.inventory.infrastructure.ProcessedSupplyOrderJpaEntity;
import org.fastfood.inventory.infrastructure.ProcessedSupplyOrderJpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// сценарий использования: приемка товара на склад
@Service
public class ReceiveStockUseCase {
    private final StockItemRepository stockItemRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру
    private final ProcessedSupplyOrderJpaRepository processedSupplyOrderJpaRepository;
    private final CriticalStockEventService criticalStockEventService;

    public ReceiveStockUseCase(StockItemRepository stockItemRepository,
                               ProcessedSupplyOrderJpaRepository processedSupplyOrderJpaRepository,
                               CriticalStockEventService criticalStockEventService) {
        this.stockItemRepository = stockItemRepository;
        this.processedSupplyOrderJpaRepository = processedSupplyOrderJpaRepository;
        this.criticalStockEventService = criticalStockEventService;
    }

    // принять (оприходовать заказ)
    @Transactional
    public void execute(UUID supplyOrderId, UUID productId, LocalDate expiryDate, double quantity) {
        // если поставка уже была принята (идемпотентность)
        if (processedSupplyOrderJpaRepository.existsById(supplyOrderId)) {
            return;
        }
        LocalDate today = LocalDate.now();
        StockItem stockItem = stockItemRepository.findById(productId)
                .orElseGet(() -> new StockItem(productId));
        boolean wasCritical = stockItem.isCritical(today);

        stockItem.receiveBatch(expiryDate, quantity);
        // сохранение обновленного агрегата через порт (адаптер сохранит в постгресе)
        stockItemRepository.save(stockItem);

        // сохранить в таблице обработанных заявок, что поставка принята
        processedSupplyOrderJpaRepository.save(new ProcessedSupplyOrderJpaEntity(supplyOrderId, LocalDateTime.now()));

        // для проверки нужно ли создать событие о критическом запасе продукта
        boolean nowCritical = stockItem.isCritical(today);
        criticalStockEventService.updateCriticalStockState(
                stockItem.getProductId(), wasCritical, nowCritical, stockItem.getAvailableStock(today));
    }

    public List<StockItem> getAllItems() {
        return stockItemRepository.findAll();
    }
}
