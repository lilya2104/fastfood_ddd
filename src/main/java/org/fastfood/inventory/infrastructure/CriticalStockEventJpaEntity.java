package org.fastfood.inventory.infrastructure;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

// таблица хранящая данные о критическом запасе, для создания событий уведомления отдел закупок
@Entity
@Table(name = "critical_stock_events")
public class CriticalStockEventJpaEntity {
    @Id
    private UUID eventId;
    private UUID productId;
    private double availableStock;
    private LocalDateTime occurredAt;
    private boolean resolved;

    public CriticalStockEventJpaEntity() {}

    public CriticalStockEventJpaEntity(UUID productId, double availableStock, LocalDateTime occurredAt) {
        this.eventId = UUID.randomUUID();
        this.productId = productId;
        this.availableStock = availableStock;
        this.occurredAt = occurredAt;
        this.resolved = false;
    }

    public UUID getEventId() {
        return eventId;
    }
    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }
    public UUID getProductId() {
        return productId;
    }
    public void setProductId(UUID productId) {
        this.productId = productId;
    }
    public double getAvailableStock() {
        return availableStock;
    }
    public void setAvailableStock(double availableStock) {
        this.availableStock = availableStock;
    }
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
    public boolean isResolved() {
        return resolved;
    }
    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }
}
