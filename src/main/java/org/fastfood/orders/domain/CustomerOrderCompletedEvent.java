package org.fastfood.orders.domain;

import java.time.LocalDateTime;
import java.util.UUID;

// факт что заказ выдан. доменное событие
public class CustomerOrderCompletedEvent {
    private final UUID orderId;
    private final LocalDateTime completedAt;
    private final double totalAmount;

    public CustomerOrderCompletedEvent(UUID orderId, LocalDateTime completedAt, double totalAmount) {
        this.orderId = orderId;
        this.completedAt = completedAt;
        this.totalAmount = totalAmount;
    }

    public UUID getOrderId() {
        return orderId;
    }
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    public double getTotalAmount() {
        return totalAmount;
    }
}
