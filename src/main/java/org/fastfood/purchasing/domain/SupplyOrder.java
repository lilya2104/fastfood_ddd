package org.fastfood.purchasing.domain;

import org.fastfood.shared.ProductsAcceptedEvent;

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
    // подтверждение заказа поставщиком
    public void confirmBySupplier() {
        if (status != OrderStatus.SEND) throw new IllegalStateException("только отправленный заказ можно подтвердить!");
        this.status = OrderStatus.CONFIRMED;
    }
    // отклонение заказа поставщиком
    public void rejectBySupplier() {
        if (status != OrderStatus.SEND) throw new IllegalStateException("только отправленный заказ можно отклонить!");
        this.status = OrderStatus.REJECTED;
    }
    // отправка поставки поставщиком
    public void dispatch() {
        if (status != OrderStatus.CONFIRMED) throw new IllegalStateException("Только подтвержденный заказ можно отгрузить");
        this.status = OrderStatus.DISPATCHED;
    }
    // прибытие поставки
    public void arrive() {
        if (status != OrderStatus.DISPATCHED) throw new IllegalStateException("Только отгруженный заказ может прибыть");
        this.status = OrderStatus.ARRIVED;
    }
    // проверка поставки
    public void checkProducts() {
        if (status != OrderStatus.ARRIVED) throw new IllegalStateException("Только прибывший заказ можно проверить");
        this.status = OrderStatus.CHECKED;
    }
    // приемка продукции
    public void acceptProducts() {
        if (status != OrderStatus.CHECKED) {
            throw new IllegalStateException("невозможно принять продукты!");
        }
        this.status = OrderStatus.ACCEPTED;
    }
    // отказ от поставки
    public void rejectProducts() {
        if (status != OrderStatus.CHECKED) throw new IllegalStateException("Только проверенный заказ можно отклонить");
        this.status = OrderStatus.RETURNED;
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
        CREATED, // отдел закупок создал черновик заказа
        SEND, // отдел закупок отправил заказ поставщику
        CONFIRMED, // поставщик подтвердил заказ
        REJECTED, // поставщик отклонил заказ
        DISPATCHED, // поставщик отправил поставку
        ARRIVED, // поставка прибыла
        CHECKED, // поставка проверяется
        ACCEPTED, // отдел закупок принял поставку
        RETURNED // отдел закупок отказался от поставки
    }
}
