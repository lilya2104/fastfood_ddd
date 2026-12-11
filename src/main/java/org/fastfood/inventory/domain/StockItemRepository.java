package org.fastfood.inventory.domain;

import java.util.Optional;
import java.util.UUID;

// порт
public interface StockItemRepository {
    Optional<StockItem> findById(UUID productId);
    void save(StockItem stockItem);
}
