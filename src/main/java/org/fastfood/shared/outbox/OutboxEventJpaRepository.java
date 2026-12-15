package org.fastfood.shared.outbox;

import jakarta.persistence.LockModeType;
import org.fastfood.shared.outbox.OutboxEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventJpaEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from OutboxEventJpaEntity e where e.processed = false")
    List<OutboxEventJpaEntity> findByProcessedFalse();
}

// docker exec -it clickhouse-server clickhouse-client --user student --password student
// SELECT * FROM completed_orders_stats;

// UPDATE outbox_event SET processed = false WHERE order_id = '';
// SELECT * FROM completed_orders_stats FINAL;

// TRUNCATE TABLE completed_orders_stats;