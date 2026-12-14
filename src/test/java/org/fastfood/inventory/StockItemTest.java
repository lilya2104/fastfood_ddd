package org.fastfood.inventory;

import org.fastfood.inventory.domain.StockItem;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class StockItemTest {
    private final LocalDate today = LocalDate.now();

    @Test // что списывается по фефо
    void fefoConsumesFromEarliestExpiryFirst() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today, 3.0);
        item.receiveBatch(today.plusDays(20), 4.0);

        item.consumeStock(5.0, today);

        assertThat(item.getAvailableStock(today)).isEqualTo(2.0);
        assertThat(item.getBatches().get(0).getQuantity()).isEqualTo(0.0);
        assertThat(item.getBatches().get(1).getQuantity()).isEqualTo(2.0);
    }

    @Test // что если в запасах недостаточно будет ошибка и ничего не спишется
    void consumeMoreThanAvailableThrowsAndDoesNotChangeState() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.plusDays(10), 3.0);
        double before = item.getAvailableStock(today);

        assertThatThrownBy(() -> item.consumeStock(5.0, today)).isInstanceOf(IllegalStateException.class);

        assertThat(item.getAvailableStock(today)).isEqualTo(before);
    }

    @Test // просрочка при списании не тронута
    void expiredBatchIsNotAvailableAndNotConsumed() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.minusDays(1), 2.0);
        item.receiveBatch(today.plusDays(10), 3.0);

        assertThat(item.getAvailableStock(today)).isEqualTo(3.0);

        item.consumeStock(3.0, today);
        assertThat(item.getAvailableStock(today)).isEqualTo(0.0);
        assertThat(item.getBatches().get(0).getQuantity()).isEqualTo(2.0);
    }

    @Test // просрочка списывается
    void writeOffExpiredRemovesOnlyExpired() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.minusDays(1), 2.0);
        item.receiveBatch(today.plusDays(10), 3.0);

        item.writeOffExpired(today);

        assertThat(item.getTotalQuantity()).isEqualTo(3.0);
    }

    @Test // при инвенторизации проверка на текущее количество и посчитанное
    void inventoryWithChangedStockIsRejected() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.plusDays(10), 5.0);

        item.consumeStock(1.0, today);

        assertThatThrownBy(() -> item.takeInventory(5.0, 5.0, today))
                .isInstanceOf(IllegalStateException.class);
        assertThat(item.getAvailableStock(today)).isEqualTo(4.0);
    }

    @Test // проверка создания партии при инвенторизации
    void inventorySurplusCreatesNewBatch() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.plusDays(10), 5.0);

        item.takeInventory(7.0, 5.0, today);

        assertThat(item.getAvailableStock(today)).isEqualTo(7.0);
    }

    @Test // проверка списания партий при инвенторизации
    void inventoryShortageConsumesFefo() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.plusDays(10), 5.0);

        item.takeInventory(2.0, 5.0, today);

        assertThat(item.getAvailableStock(today)).isEqualTo(2.0);
    }

    @Test // проверка нехватки продукта
    void isCriticalWhenLessThanThree() {
        StockItem item = new StockItem(java.util.UUID.randomUUID());
        item.receiveBatch(today.plusDays(10), 2.0);
        assertThat(item.isCritical(today)).isTrue();

        item.receiveBatch(today.plusDays(10), 5.0);
        assertThat(item.isCritical(today)).isFalse();
    }
}
