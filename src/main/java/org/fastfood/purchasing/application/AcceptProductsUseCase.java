package org.fastfood.purchasing.application;

import jakarta.transaction.Transactional;
import org.fastfood.shared.ProductsAcceptedEvent;
import org.fastfood.purchasing.domain.SupplyOrder;
import org.fastfood.purchasing.domain.SupplyOrderRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

// сценарий использования: приемка товара ( для отдела закупки)
@Service
public class AcceptProductsUseCase {
    private final SupplyOrderRepository supplyOrderRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру
    private final ApplicationEventPublisher eventPublisher;

    public AcceptProductsUseCase(SupplyOrderRepository supplyOrderRepository, ApplicationEventPublisher eventPublisher) {
        this.supplyOrderRepository = supplyOrderRepository;
        this.eventPublisher = eventPublisher;
    }

    // отдел закупик фиксирует факт принятия поставки складом
    @Transactional
    public void execute(UUID orderId, LocalDate expiryDate) {
        if (expiryDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("стекший строк годности поставки! сделайте отказ");
        }
        SupplyOrder order = supplyOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("заказ не найден!"));
        // проверка бизнес-логики
        order.acceptProducts();
        supplyOrderRepository.save(order);

        // создание события со сроком годности и его публикация для inventory
        ProductsAcceptedEvent event = new ProductsAcceptedEvent(
                order.getOrderId(), order.getProductId(), expiryDate, order.getQuantity()
        );
        eventPublisher.publishEvent(event); // публикация события о том что поставка принята для inventory
    }
}
