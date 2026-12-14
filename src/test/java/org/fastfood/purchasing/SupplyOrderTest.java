package org.fastfood.purchasing;

import org.fastfood.purchasing.domain.SupplyOrder;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class SupplyOrderTest {
    private SupplyOrder newOrder() {
        return new SupplyOrder(UUID.randomUUID(), UUID.randomUUID(), 10);
    }

    @Test // отправить можно только заказ со статусом create
    void sendFromCreatedOnly() {
        SupplyOrder order = newOrder();
        order.sendToSupplier();
        assertThat(order.getStatus()).isEqualTo(SupplyOrder.OrderStatus.SEND);

        assertThatThrownBy(order::sendToSupplier).isInstanceOf(IllegalStateException.class);
    }

    @Test // принять можно только проверенный заказ
    void acceptRequiresChecked() {
        SupplyOrder order = newOrder();
        assertThatThrownBy(order::acceptProducts).isInstanceOf(IllegalStateException.class);
    }

    @Test // весь успешный путь закупки
    void fullHappyPath() {
        SupplyOrder order = newOrder();
        order.sendToSupplier();
        order.confirmBySupplier();
        order.dispatch();
        order.arrive();
        order.checkProducts();
        order.acceptProducts();

        assertThat(order.getStatus()).isEqualTo(SupplyOrder.OrderStatus.ACCEPTED);
    }

    @Test // путь закупик при отказе
    void rejectProductsGoesToReturned() {
        SupplyOrder order = newOrder();
        order.sendToSupplier();
        order.confirmBySupplier();
        order.dispatch();
        order.arrive();
        order.checkProducts();
        order.rejectProducts();

        assertThat(order.getStatus()).isEqualTo(SupplyOrder.OrderStatus.RETURNED);
    }
}
