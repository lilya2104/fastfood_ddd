package org.fastfood.inventory.application;

import org.fastfood.inventory.infrastructure.CriticalStockEventJpaEntity;
import org.fastfood.inventory.infrastructure.CriticalStockEventJpaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CriticalStockEventService {
    private final CriticalStockEventJpaRepository criticalStockEventJpaRepository;

    public CriticalStockEventService(CriticalStockEventJpaRepository criticalStockEventJpaRepository) {
        this.criticalStockEventJpaRepository = criticalStockEventJpaRepository;
    }

    public void updateCriticalStockState(UUID productId, boolean wasCritical,
                                         boolean nowCritical, double availableStock) {
        if (!wasCritical && nowCritical) {
            // если критический запас - создается событие
            criticalStockEventJpaRepository.save(new CriticalStockEventJpaEntity(
                    productId, availableStock, LocalDateTime.now()));
        } else if (wasCritical && !nowCritical) {
            // если запас больше не критический - закрытие событий
            criticalStockEventJpaRepository.findByResolvedFalse().stream()
                    .filter(e -> e.getProductId().equals(productId))
                    .forEach(e -> {
                        e.setResolved(true);
                        criticalStockEventJpaRepository.save(e);
                    });
        }
    }
}
