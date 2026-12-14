package org.fastfood.orders.application;

import jakarta.transaction.Transactional;
import org.fastfood.shared.outbox.OutboxEventJpaEntity;
import org.fastfood.shared.outbox.OutboxEventJpaRepository;
import org.fastfood.orders.domain.CustomerOrder;
import org.fastfood.orders.domain.CustomerOrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

// сценарий использования: создание заказа, добавлени блюд, передача на кухню и тд
@Service
public class OrderUseCase {
    private final CustomerOrderRepository customerOrderRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру
    private final OutboxEventJpaRepository outboxRepository;

    public OrderUseCase(CustomerOrderRepository customerOrderRepository, OutboxEventJpaRepository outboxRepository) {
        this.customerOrderRepository = customerOrderRepository;
        this.outboxRepository = outboxRepository;
    }

    // создать заказ на кассе
    @Transactional
    public void createOrder(UUID orderId) {
        customerOrderRepository.save(new CustomerOrder(orderId));
    }

    // добавить в заказ блюдо
    @Transactional
    public void addItem(UUID orderId, String name, double price) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.addItem(name, price);
        customerOrderRepository.save(order);
    }

    // удалить из заказа блюдо
    @Transactional
    public void removeItem(UUID orderId, UUID itemId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.removeItem(itemId);
        customerOrderRepository.save(order);
    }

    // передать заказ на кухню для приготовления
    @Transactional
    public void placeOrder(UUID orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.placeOrder();
        customerOrderRepository.save(order);
    }

    // начать готовить блюда из заказа
    @Transactional
    public void startCooking(UUID orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.startCooking();
        customerOrderRepository.save(order);
    }

    // все блюда из заказа приготовлены
    @Transactional
    public void readyOrder(UUID orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.readyOrder();
        customerOrderRepository.save(order);
    }

    // отметить что блюдо из заказа готово
    @Transactional
    public void markItemPrepared(UUID orderId, UUID itemId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.markItemPrepared(itemId);
        customerOrderRepository.save(order);
    }

    // заказ приготовлен, нужно зафиксировать событие для официанта
    @Transactional
    public void completeOrder(UUID orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.completeOrder();
        // сохраняем новое состояние агрегата
        customerOrderRepository.save(order);

        // outbox в этой же транзакции, чтоб если что-то упадет, откатится и заказ и outbox
        OutboxEventJpaEntity outbox = new OutboxEventJpaEntity(
                order.getOrderId(),
                LocalDateTime.now(),
                order.getTotalAmount()
        );
        outboxRepository.save(outbox);
    }

    @Transactional
    public void cancelOrder(UUID orderId) {
        CustomerOrder order = customerOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("заказ не найден!"));
        order.cancel();
        customerOrderRepository.save(order);
    }
}
