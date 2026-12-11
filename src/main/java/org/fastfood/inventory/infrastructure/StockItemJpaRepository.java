package org.fastfood.inventory.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, UUID> { }
