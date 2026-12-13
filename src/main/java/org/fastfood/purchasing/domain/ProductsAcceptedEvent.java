package org.fastfood.purchasing.domain;

import java.time.LocalDate;
import java.util.UUID;

// факт что продукты приняли. доменное событие
public class ProductsAcceptedEvent {
    private final UUID supplyOrderId;
    private final UUID productId;
    private final LocalDate expiryDate;
    private final int quantity;

    public ProductsAcceptedEvent(UUID supplyOrderId, UUID productId, LocalDate expiryDate, int quantity) {
        this.supplyOrderId = supplyOrderId;
        this.productId = productId;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
    }

    public UUID getSupplyOrderId() {
        return supplyOrderId;
    }
    public UUID getProductId() {
        return productId;
    }
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    public int getQuantity() {
        return quantity;
    }
}
