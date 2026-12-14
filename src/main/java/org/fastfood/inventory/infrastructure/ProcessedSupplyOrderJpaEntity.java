package org.fastfood.inventory.infrastructure;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

// таблица для обработанных заявок (принятых поставок)
// нужен для предотвращения приемок поставок, которые ранее уже были приняты (идемпотентности)
@Entity
@Table(name = "processed_supply_orders")
public class ProcessedSupplyOrderJpaEntity {
    @Id
    private UUID supplyOrderId;
    private LocalDateTime processedAt;

    public ProcessedSupplyOrderJpaEntity() {}
    public ProcessedSupplyOrderJpaEntity(UUID supplyOrderId, LocalDateTime processedAt) {
        this.supplyOrderId = supplyOrderId;
        this.processedAt = processedAt;
    }

    public UUID getSupplyOrderId() {
        return supplyOrderId;
    }
    public void setSupplyOrderId(UUID supplyOrderId) {
        this.supplyOrderId = supplyOrderId;
    }
    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
