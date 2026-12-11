package org.fastfood.purchasing.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// порт
public interface SupplyOrderRepository {
    Optional<SupplyOrder> findById(UUID orderId);
    void save(SupplyOrder supplyOrder);
    List<SupplyOrder> findAll();
}
