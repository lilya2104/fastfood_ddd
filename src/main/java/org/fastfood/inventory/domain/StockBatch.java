package org.fastfood.inventory.domain;

import java.time.LocalDate;
import java.util.UUID;

// партия продукта. сущность
public class StockBatch {
    private final UUID batchId;
    private LocalDate expiryDate;
    private double quantity;

    public StockBatch(UUID batchId, LocalDate expiryDate, double quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("количество партии должно быть положительным!");
        }
        this.batchId = batchId;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
    }

    // списать определенное количество продукта из партии
    public void consume(double amount) {
        if (amount > quantity) {
            throw new IllegalArgumentException("нельзя списать больше, чем есть в партии!");
        }
        this.quantity -= amount;
    }

    // истек ли срок годности
    public boolean isExpired(LocalDate today) {
        return today.isAfter(expiryDate);
    }

    public UUID getBatchId() {
        return batchId;
    }
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    public double getQuantity() {
        return quantity;
    }
}
