package org.fastfood.inventory.infrastructure;

import org.fastfood.inventory.domain.StockBatch;
import org.fastfood.inventory.domain.StockItem;
import org.fastfood.inventory.domain.StockItemRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

// реализует порт (интерфейс StockItemRepository). адаптер
@Component
public class StockItemRepositoryAdapter implements StockItemRepository {
    private final StockItemJpaRepository jpaRepository;

    public StockItemRepositoryAdapter(StockItemJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<StockItem> findById(UUID productId) {
        return jpaRepository.findById(productId)
                .map(this::toDomain);
    }

    @Override
    public void save(StockItem stockItem) {
        StockItemJpaEntity jpaEntity = toJpa(stockItem);
        jpaRepository.save(jpaEntity);
    }

    @Override
    public List<StockItem> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    // маппер
    private StockItem toDomain(StockItemJpaEntity jpa) {
        StockItem domain = new StockItem(jpa.getProductId());
        for (StockBatchJpaEntity b : jpa.getBatches()) {
            domain.addBatchFromDb(new StockBatch(b.getBatchId(), b.getExpiryDate(), b.getQuantity()));
        }
        return domain;
    }

    // маппер
    private StockItemJpaEntity toJpa(StockItem domain) {
        StockItemJpaEntity jpa = new StockItemJpaEntity(domain.getProductId());
        List<StockBatchJpaEntity> jpaBatch = domain.getBatches().stream()
                .map(b -> new StockBatchJpaEntity(b.getBatchId(), b.getExpiryDate(), b.getQuantity()))
                .collect(Collectors.toList());
        jpa.setBatches(jpaBatch);
        return jpa;
    }
}
