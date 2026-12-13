package org.fastfood.inventory.application;

import jakarta.transaction.Transactional;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// сценарий использования: списание просрочки
@Service
public class WriteOffExpiredUseCase {
    private final StockItemRepository stockItemRepository;
    // порт, а не адаптер, потому что application знает только про домен, но не знает про инфрастуктуру

    public WriteOffExpiredUseCase(StockItemRepository stockItemRepository) {
        this.stockItemRepository = stockItemRepository;
    }

    @Transactional
    public String execute() {
        List<StockItem> allItems = stockItemRepository.findAll();
        List<String> report = new ArrayList<>();

        for (StockItem item : allItems) {
            double before = item.getTotalQuantity();
            item.writeOffExpired(LocalDate.now());
            double after = item.getTotalQuantity();

            double writtenOff = before - after;
            if (writtenOff > 0) {
                report.add("продукт " + item.getProductId() + ": списано " + writtenOff + " единиц");
                // сохранение обновленного агрегата через порт (адаптер сохранит в постгресе)
                stockItemRepository.save(item);
            }
        }
        if (report.isEmpty()) {
            return "просроченных партий не найдено";
        }
        return "списано: " + String.join(", ", report);
    }
}
