package org.fastfood.purchasing.infrastructure;

import org.fastfood.purchasing.domain.SupplyOrder;
import org.fastfood.purchasing.domain.SupplyOrderRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

// реализует порт (интерфейс SupplyOrderRepository). адаптер
@Component
public class SupplyOrderRepositoryAdapter implements SupplyOrderRepository {
    private final SupplyOrderJpaRepository jpaRepository;

    public SupplyOrderRepositoryAdapter(SupplyOrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<SupplyOrder> findById(UUID orderId) {
        return jpaRepository.findById(orderId).map(this::toDomain);
    }

    @Override
    public void save(SupplyOrder order) {
        jpaRepository.save(toJpa(order));
    }

    @Override
    public List<SupplyOrder> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    // маппер
    private SupplyOrder toDomain(SupplyOrderJpaEntity jpa) {
        return new SupplyOrder(
                jpa.getOrderId(),
                jpa.getProductId(),
                jpa.getQuantity(),
                SupplyOrder.OrderStatus.valueOf(jpa.getStatus())
        );
    }

    // маппер
    private SupplyOrderJpaEntity toJpa(SupplyOrder domain) {
        SupplyOrderJpaEntity jpa = new SupplyOrderJpaEntity();
        jpa.setOrderId(domain.getOrderId());
        jpa.setProductId(domain.getProductId());
        jpa.setQuantity(domain.getQuantity());
        jpa.setStatus(domain.getStatus().name());
        return jpa;
    }

}
