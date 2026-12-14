package org.fastfood.purchasing.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SupplyOrderJpaRepository extends JpaRepository<SupplyOrderJpaEntity, UUID> { }
