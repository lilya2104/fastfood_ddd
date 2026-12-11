package org.fastfood.orders.infrastructure;

import org.fastfood.orders.domain.CustomerOrder;
import org.fastfood.orders.domain.CustomerOrderRepository;
import org.fastfood.orders.domain.OrderItem;
import org.fastfood.purchasing.domain.SupplyOrder;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
// реализует порт (интерфейс CustomerOrderRepository). адаптер
public class CustomerOrderRepositoryAdapter implements CustomerOrderRepository {
    private final CustomerOrderJpaRepository jpaRepository;

    public CustomerOrderRepositoryAdapter(CustomerOrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<CustomerOrder> findById(UUID orderId) {
        return jpaRepository.findById(orderId).map(this::toDomain);
    }

    @Override
    public void save(CustomerOrder customerOrder) {
        jpaRepository.save(toJpa(customerOrder));
    }

    @Override
    public List<CustomerOrder> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    // маппер
    private CustomerOrder toDomain(CustomerOrderJpaEntity jpa) {
        CustomerOrder domain = new CustomerOrder(jpa.getOrderId(), CustomerOrder.OrderStatus.valueOf(jpa.getStatus()));
        for (OrderItemJpaEntity i : jpa.getItems()) {
            domain.addItemsFromDb(new OrderItem(i.getItemId(), i.getName(), i.getPrice(), i.isPrepared()));
        }
        return domain;
    }

    // маппер
    private CustomerOrderJpaEntity toJpa(CustomerOrder domain) {
        CustomerOrderJpaEntity jpa = new CustomerOrderJpaEntity();
        jpa.setOrderId(domain.getOrderId());
        jpa.setStatus(domain.getStatus().name());

        List<OrderItemJpaEntity> jpaItems = domain.getItems().stream()
                .map(i -> {
                    OrderItemJpaEntity jpaItem = new OrderItemJpaEntity(i.getItemId(), i.getName(), i.getPrice());
                    jpaItem.setPrepared(i.isPrepared());
                    return jpaItem;
                })
                .collect(Collectors.toList());

        jpa.setItems(jpaItems);
        return jpa;
    }
}
