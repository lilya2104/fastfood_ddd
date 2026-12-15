package org.fastfood.orders.domain;

import java.util.ArrayList;
import java.util.UUID;

// заказ посетителя. агрегат
public class CustomerOrder {
    private final UUID orderId;
    private final ArrayList<OrderItem> items = new ArrayList<>();
    private OrderStatus status;

    public CustomerOrder(UUID orderId) {
        this.orderId = orderId;
        this.status = OrderStatus.DRAFT;
    }

    public CustomerOrder(UUID orderId, OrderStatus status) {
        this.orderId = orderId;
        this.status = status;
    }

    // добавление блюда в заказ
    public void addItem(String name, double price) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("нельзя изменить заказ, который уже готовится!");
        }
        items.add(new OrderItem(UUID.randomUUID(), name, price));
    }
    // удалить блюдо из заказа
    public void removeItem(UUID itemId) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("нельзя изменить заказ, который уже готовится!");
        }
        items.removeIf(i -> i.getItemId().equals(itemId));
    }
    // передать на кухню
    public void placeOrder() {
        if (status != OrderStatus.DRAFT || items.isEmpty()) {
            throw new IllegalStateException("нельзя отправить на кухню пустой заказ!");
        }
        this.status = OrderStatus.PLACED;
    }
    // передача заказа на кухню
    public void startCooking() {
        if (status != OrderStatus.PLACED) {
            throw new IllegalStateException("заказ не передан на кухню!");
        }
        this.status = OrderStatus.COOKING;
    }
    // заказ приготовился
    public void readyOrder() {
        if (status != OrderStatus.COOKING) {
            throw new IllegalStateException("заказ не готовится!");
        }
        if (!isAllItemsPrepared()) {
            throw new IllegalStateException("не все блюда заказа приготовлены!");
        }
        this.status = OrderStatus.READY;
    }
    // выдать заказ посетителю
    public void completeOrder() {
        if (status != OrderStatus.READY) {
            throw new IllegalStateException("заказ еще не готов!");
        }
        this.status = OrderStatus.COMPLETED;
    }
    // отменить заказ
    public void cancel() {
        if (status != OrderStatus.DRAFT && status != OrderStatus.PLACED) {
            throw new IllegalStateException("отмена возможна только до начала приготовления!");
        }
        this.status = OrderStatus.CANCELLED;
    }

    // отметить, что конкретное блюдо готово
    public void markItemPrepared(UUID itemId) {
        if (status != OrderStatus.COOKING) {
            throw new IllegalStateException("нельзя отметить готовность блюда, если заказ не готовится!");
        }
        OrderItem item = items.stream()
                .filter(i -> i.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("позиция не найдена!"));
        item.setPrepared();
    }
    // проверить все ли блюда готовы
    public boolean isAllItemsPrepared() {
        return !items.isEmpty() && items.stream().allMatch(OrderItem::isPrepared);
    }

    public UUID getOrderId() {
        return orderId;
    }
    public ArrayList<OrderItem> getItems() {
        return items;
    }
    public OrderStatus getStatus() {
        return status;
    }

    public double getTotalAmount() {
        return items.stream().mapToDouble(OrderItem::getPrice).sum();
    }

    public void addItemsFromDb(OrderItem item) {
        this.items.add(item);
    }

    public enum OrderStatus {
        DRAFT, // черновик заказа
        PLACED, // заказ передан на кухню
        COOKING, // заказ готовится
        READY, // заказ готов
        COMPLETED, // заказ выдан гостю
        CANCELLED // отменен
    }
}
