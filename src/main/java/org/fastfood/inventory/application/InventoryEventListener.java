package org.fastfood.inventory.application;

import org.fastfood.shared.ProductsAcceptedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventListener {
    private final ReceiveStockUseCase receiveStockUseCase;

    public InventoryEventListener(ReceiveStockUseCase receiveStockUseCase) {
        this.receiveStockUseCase = receiveStockUseCase;
    }

    // подписываемся на событие
    @EventListener
    public void handleProductsAccepted(ProductsAcceptedEvent event) {
        System.out.println("получено событие: для продукта " + event.getProductId());
        // после получения события осуществляется приемка поставки складом (в запасы добавляется продукт или поставка)
        receiveStockUseCase.execute(
                event.getSupplyOrderId(), event.getProductId(), event.getExpiryDate(), event.getQuantity());
    }
}
