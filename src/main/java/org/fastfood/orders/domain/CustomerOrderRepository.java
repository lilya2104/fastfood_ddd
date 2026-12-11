package org.fastfood.orders.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// порт
public interface CustomerOrderRepository {
    Optional<CustomerOrder> findById(UUID orderId);
    void save(CustomerOrder order);
    List<CustomerOrder> findAll();
}
