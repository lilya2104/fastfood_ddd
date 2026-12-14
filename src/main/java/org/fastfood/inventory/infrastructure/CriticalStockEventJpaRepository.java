package org.fastfood.inventory.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CriticalStockEventJpaRepository extends JpaRepository<CriticalStockEventJpaEntity, UUID> {
    List<CriticalStockEventJpaEntity> findByResolvedFalse();
}
