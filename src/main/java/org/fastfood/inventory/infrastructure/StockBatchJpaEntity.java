package org.fastfood.inventory.infrastructure;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "stock_batches")
public class StockBatchJpaEntity {
    @Id
    private UUID batchId;
    private LocalDate expiryDate;
    private double quantity;

    public StockBatchJpaEntity() {}

    public StockBatchJpaEntity(UUID batchId, LocalDate expiryDate, double quantity) {
        this.batchId = batchId;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
    }

    public UUID getBatchId() {
        return batchId;
    }
    public void setBatchId(UUID batchId) {
        this.batchId = batchId;
    }
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    public double getQuantity() {
        return quantity;
    }
    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }
}
