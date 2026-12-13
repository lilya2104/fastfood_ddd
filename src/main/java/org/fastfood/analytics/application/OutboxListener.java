package org.fastfood.analytics.application;

import jakarta.transaction.Transactional;
import org.fastfood.analytics.infrastructure.OutboxEventJpaEntity;
import org.fastfood.analytics.infrastructure.OutboxEventJpaRepository;
import org.fastfood.orders.domain.CustomerOrderCompletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// слушает событие CustomerOrderCompletedEvent о том, что заказ выдан, и сохраняет в таблицу outbox_events
@Component
public class OutboxListener {
    private final OutboxEventJpaRepository outboxEventJpaRepository;

    public OutboxListener(OutboxEventJpaRepository outboxEventJpaRepository) {
        this.outboxEventJpaRepository = outboxEventJpaRepository;
    }

    @EventListener
    @Transactional
    public void handleOrderCompleted(CustomerOrderCompletedEvent event) {
        OutboxEventJpaEntity outboxEvent = new OutboxEventJpaEntity(
                event.getOrderId(), event.getCompletedAt(), event.getTotalAmount()
        );
        outboxEventJpaRepository.save(outboxEvent);
    }
}
