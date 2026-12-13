package org.fastfood.inventory.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

// запас продуктов на складе. агрегат
public class StockItem {
    private final UUID productId;
    private final List<StockBatch> batches = new ArrayList<>();

    public StockItem(UUID productId) {
        this.productId = productId;
    }

    // приемка новой партии на склад
    public void receiveBatch(LocalDate expiryDate, double quantity) {
        this.batches.add(new StockBatch(UUID.randomUUID(), expiryDate, quantity));
    }

    // списание расхода по fefo
    public void consumeStock(double amount, LocalDate today) {
        if (amount <= 0) {
            throw new IllegalArgumentException("расход должен быть положительным!");
        }

        // хватает ли доступного запаса
        double totalAvailable = getAvailableStock(today);
        if (totalAvailable < amount) {
            throw new IllegalStateException("недостаточно пригодного запаса для списания!");
        }

        // сортировка партии по сроку годности (fefo)
        List<StockBatch> availableBatches = batches.stream()
                .filter(b -> !b.isExpired(today))
                .sorted(Comparator.comparing(StockBatch::getExpiryDate))
                .toList();

        // списание по fefo из партий
        double remainingToConsume = amount;
        for (StockBatch batch : availableBatches) {
            if (remainingToConsume <= 0) break;

            double toTake = Math.min(batch.getQuantity(), remainingToConsume);
            batch.consume(toTake);
            remainingToConsume -= toTake;
        }
    }

    // списание просроченных партий
    public void writeOffExpired(LocalDate today) {
        batches.stream()
                .filter(b -> b.isExpired(today))
                .forEach(b -> b.consume(b.getQuantity()));
    }

    // инвентаризация
    public void takeInventory(double actualQuantity, LocalDate today) {
        if (actualQuantity < 0) {
            throw new IllegalArgumentException("фактическое количество не может быть отрицательным");
        }
        double current = getAvailableStock(today);

        if (actualQuantity > current) {
            receiveBatch(today.plusDays(30), actualQuantity - current);
        } else if (actualQuantity < current) {
            consumeStock(current - actualQuantity, today);
        }
    }

    // проверка на критический запас
    public boolean isCritical(LocalDate today) {
        return getAvailableStock(today) < 3.0;
    }

    public double getAvailableStock(LocalDate today) {
        return batches.stream()
                .filter(b -> !b.isExpired(today))
                .mapToDouble(StockBatch::getQuantity)
                .sum();
    }
    public double getTotalQuantity() {
        return batches.stream().mapToDouble(StockBatch::getQuantity).sum();
    }

    public void addBatchFromDb(StockBatch batch) {
        this.batches.add(batch);
    }

    public UUID getProductId() {
        return productId;
    }
    public List<StockBatch> getBatches() {
        return List.copyOf(batches);
    }
}
