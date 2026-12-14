package org.fastfood.orders;

import org.fastfood.orders.application.OrderUseCase;
import org.fastfood.orders.domain.CustomerOrder;
import org.fastfood.orders.domain.CustomerOrderRepository;
import org.fastfood.shared.outbox.OutboxEventJpaEntity;
import org.fastfood.shared.outbox.OutboxEventJpaRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

public class OrderUseCaseOutboxTest {
    @Test // при выдаче заказа в той же транзакции пишется outbox
    void completeOrderWritesOutboxInSameCall() {
        CustomerOrderRepository orderRepo = mock(CustomerOrderRepository.class);
        OutboxEventJpaRepository outboxRepo = mock(OutboxEventJpaRepository.class);
        OrderUseCase useCase = new OrderUseCase(orderRepo, outboxRepo);

        UUID orderId = UUID.randomUUID();
        CustomerOrder order = new CustomerOrder(orderId);
        order.addItem("пицца", 300);
        order.placeOrder();
        order.startCooking();
        order.markItemPrepared(order.getItems().get(0).getItemId());
        order.readyOrder();

        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));

        useCase.completeOrder(orderId);

        verify(orderRepo).save(order);
        verify(outboxRepo).save(any(OutboxEventJpaEntity.class));
    }
}
