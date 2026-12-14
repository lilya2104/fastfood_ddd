package org.fastfood.inventory.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProcessedSupplyOrderJpaRepository extends JpaRepository<ProcessedSupplyOrderJpaEntity, UUID> { }
