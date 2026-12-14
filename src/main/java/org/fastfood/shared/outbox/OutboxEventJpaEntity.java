package org.fastfood.shared.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

// таблица в постгресе для кликхауса.выолняет транзакции OrderUseCase.completeOrder
@Entity
@Table(name = "outbox_event")
public class OutboxEventJpaEntity {
    @Id
    private UUID id;
    private UUID orderId;
    private LocalDateTime completedAt;
    private double totalAmount;
    private boolean processed;
    private int attempts;
    @Column(length = 2000)
    private String lastError;

    public OutboxEventJpaEntity() {
    }
    public OutboxEventJpaEntity(UUID orderId, LocalDateTime completedAt, double totalAmount) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.completedAt = completedAt;
        this.totalAmount = totalAmount;
        this.processed = false;
        this.attempts = 0;
    }

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public UUID getOrderId() {
        return orderId;
    }
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    public double getTotalAmount() {
        return totalAmount;
    }
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    public boolean isProcessed() {
        return processed;
    }
    public void setProcessed(boolean processed) {
        this.processed = processed;
    }
    public int getAttempts() {
        return attempts;
    }
    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }
    public String getLastError() {
        return lastError;
    }
    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}
