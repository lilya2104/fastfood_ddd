package org.fastfood.purchasing.domain;

import java.time.LocalDate;
import java.util.UUID;

// заказ поставщику. агрегат
public class SupplyOrder {
    private final UUID orderId;
    private UUID productId;
    private int quantity;
    private OrderStatus status;

    private ProductsAcceptedEvent pendingEvent;
    // событие которое нужно опубликовать

    public SupplyOrder(UUID orderId, UUID productId, int quantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = OrderStatus.CREATED;
    }
    public SupplyOrder(UUID orderId, UUID productId, int quantity, OrderStatus status) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
    }

    // команда (намерение) отправки заказа поставщику
    public void sendToSupplier() {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("можно отправить только созданный заказ!");
        }
        this.status = OrderStatus.SEND;
    }

    // команда (намерение) приемки продукции
    public void acceptProducts() {
        if (status != OrderStatus.SEND) {
            throw new IllegalStateException("нельзя принять продукты, если заказ не был отправлен!");
        }
        this.status = OrderStatus.ACCEPTED;
    }

    public UUID getOrderId() {
        return orderId;
    }
    public UUID getProductId() {
        return productId;
    }
    public int getQuantity() {
        return quantity;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public enum OrderStatus {
        CREATED,
        SEND,
        ACCEPTED
    }
}
