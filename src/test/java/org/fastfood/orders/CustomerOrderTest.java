package org.fastfood.orders;

import org.fastfood.orders.domain.CustomerOrder;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class CustomerOrderTest {
    @Test // нельзя передать пустой заказ на кухню
    void cannotPlaceEmptyOrder() {
        CustomerOrder order = new CustomerOrder(UUID.randomUUID());

        assertThatThrownBy(order::placeOrder).isInstanceOf(IllegalStateException.class);
        assertThat(order.getStatus()).isEqualTo(CustomerOrder.OrderStatus.DRAFT);
    }

    @Test // нельзя добавить блюдо после передачи на кухню
    void cannotAddItemAfterPlaced() {
        CustomerOrder order = new CustomerOrder(UUID.randomUUID());
        order.addItem("пицца", 300);
        order.placeOrder();

        assertThatThrownBy(() -> order.addItem("кола", 100)).isInstanceOf(IllegalStateException.class);
    }

    @Test // отменить заказ можно в черновике и после передачи на кухню
    void cancelAllowedInDraftAndPlaced() {
        CustomerOrder draft = new CustomerOrder(UUID.randomUUID());
        draft.cancel();
        assertThat(draft.getStatus()).isEqualTo(CustomerOrder.OrderStatus.CANCELLED);

        CustomerOrder placed = new CustomerOrder(UUID.randomUUID());
        placed.addItem("пицца", 300);
        placed.placeOrder();
        placed.cancel();
        assertThat(placed.getStatus()).isEqualTo(CustomerOrder.OrderStatus.CANCELLED);
    }

    @Test // отменить заказ нельзя после начала приготовления
    void cancelForbiddenAfterCookingStarted() {
        CustomerOrder order = new CustomerOrder(UUID.randomUUID());
        order.addItem("пицца", 300);
        order.placeOrder();
        order.startCooking();

        assertThatThrownBy(order::cancel).isInstanceOf(IllegalStateException.class);
        assertThat(order.getStatus()).isEqualTo(CustomerOrder.OrderStatus.COOKING);
    }

    @Test // заказ готов только когда готовы все позиции
    void readyRequiresAllItemsPrepared() {
        CustomerOrder order = new CustomerOrder(UUID.randomUUID());
        order.addItem("пицца", 300);
        order.addItem("кола", 100);
        order.placeOrder();
        order.startCooking();

        UUID first = order.getItems().get(0).getItemId();
        UUID second = order.getItems().get(1).getItemId();

        order.markItemPrepared(first);
        assertThatThrownBy(order::readyOrder).isInstanceOf(IllegalStateException.class);

        order.markItemPrepared(second);
        order.readyOrder();
        assertThat(order.getStatus()).isEqualTo(CustomerOrder.OrderStatus.READY);
    }

    @Test // выдать можно только готовый заказ
    void completeRequiresReady() {
        CustomerOrder order = new CustomerOrder(UUID.randomUUID());
        order.addItem("пицца", 300);
        order.placeOrder();
        order.startCooking();

        assertThatThrownBy(order::completeOrder).isInstanceOf(IllegalStateException.class);
    }
}
