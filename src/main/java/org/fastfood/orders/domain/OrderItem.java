package org.fastfood.orders.domain;

import java.util.UUID;

// блюдо в заказе посетителя. сущность
public class OrderItem {
    private final UUID itemId;
    private final String name;
    private final double price;
    private boolean prepared;

    public OrderItem(UUID itemId, String name, double price) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.prepared = false;
    }

    public OrderItem(UUID itemId, String name, double price, boolean prepared) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.prepared = prepared;
    }

    public void setPrepared() {
        this.prepared = true;
    }

    public UUID getItemId() {
        return itemId;
    }
    public String getName() {
        return name;
    }
    public double getPrice() {
        return price;
    }
    public boolean isPrepared() {
        return prepared;
    }
}
