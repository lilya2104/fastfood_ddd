package org.fastfood.analytics.application;

import jakarta.transaction.Transactional;
import org.fastfood.analytics.infrastructure.ClickHouseHttpAdapter;
import org.fastfood.shared.outbox.OutboxEventJpaEntity;
import org.fastfood.shared.outbox.OutboxEventJpaRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class OutboxRelayWorker {
    private final OutboxEventJpaRepository outboxRepository;
    private final ClickHouseHttpAdapter clickHouseAdapter;

    public OutboxRelayWorker(OutboxEventJpaRepository outboxRepository, ClickHouseHttpAdapter clickHouseAdapter) {
        this.outboxRepository = outboxRepository;
        this.clickHouseAdapter = clickHouseAdapter;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processOutboxEvents() {
        // список необработанных событий (неотправленных в кликхаус)
        List<OutboxEventJpaEntity> events = outboxRepository.findByProcessedFalse();

        for (OutboxEventJpaEntity event : events) {
            try {
                clickHouseAdapter.insertCompletedOrder(
                        event.getId(), event.getOrderId(), event.getCompletedAt(), event.getTotalAmount());
                event.setProcessed(true);
                event.setLastError(null);
                outboxRepository.save(event);

                System.out.println("cобытие " + event.getOrderId() + " перенесено в ClickHouse");
            } catch (Exception e) {
                event.setAttempts(event.getAttempts()+1);
                event.setLastError(e.getMessage());
                outboxRepository.save(event);
                System.err.println("попытка отправки в ClickHouse №" + event.getAttempts() + ": " + e.getMessage());
            }
        }
    }
}
