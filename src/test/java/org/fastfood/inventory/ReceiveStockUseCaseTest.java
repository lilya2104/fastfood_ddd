package org.fastfood.inventory;

import org.fastfood.inventory.application.CriticalStockEventService;
import org.fastfood.inventory.application.ReceiveStockUseCase;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.fastfood.inventory.infrastructure.ProcessedSupplyOrderJpaEntity;
import org.fastfood.inventory.infrastructure.ProcessedSupplyOrderJpaRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import static org.mockito.Mockito.*;

public class ReceiveStockUseCaseTest {
    @Test // повторная приемка одной поставки не добавляет новую партию
    void secondReceiveWithSameSupplyOrderIsNoop() {
        StockItemRepository stockRepo = mock(StockItemRepository.class);
        ProcessedSupplyOrderJpaRepository processedRepo = mock(ProcessedSupplyOrderJpaRepository.class);
        CriticalStockEventService criticalService = mock(CriticalStockEventService.class);
        ReceiveStockUseCase useCase = new ReceiveStockUseCase(stockRepo, processedRepo, criticalService);

        UUID supplyOrderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        // настройка мока
        when(processedRepo.existsById(supplyOrderId)).thenReturn(false);
        when(stockRepo.findById(productId)).thenReturn(Optional.of(new StockItem(productId)));

        useCase.execute(supplyOrderId, productId, LocalDate.now().plusDays(10), 5.0);
        // первая приемка сохранила партию, таблица идемпотентности была вызвана 1 раз
        verify(stockRepo, times(1)).save(any());
        verify(processedRepo, times(1)).save(any(ProcessedSupplyOrderJpaEntity.class));

        // снова настройка мока но будто партия уже добавлена
        when(processedRepo.existsById(supplyOrderId)).thenReturn(true);

        // повторный вызов с тем же айди уже обработан
        useCase.execute(supplyOrderId, productId, LocalDate.now().plusDays(10), 5.0);
        verify(stockRepo, times(1)).save(any());
    }
}
