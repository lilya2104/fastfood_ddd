package org.fastfood.orders.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CustomerOrderJpaRepository extends JpaRepository<CustomerOrderJpaEntity, UUID> { }
