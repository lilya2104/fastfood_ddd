package org.fastfood.inventory.infrastructure;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "stock_items")
public class StockItemJpaEntity {
    @Id
    private UUID productId;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "stock_item_id")
    private List<StockBatchJpaEntity> batches = new ArrayList<>();

    public StockItemJpaEntity() {}
    public StockItemJpaEntity(UUID productId) {
        this.productId = productId;
    }

    public UUID getProductId() {
        return productId;
    }
    public void setProductId(UUID productId) {
        this.productId = productId;
    }
    public List<StockBatchJpaEntity> getBatches() {
        return batches;
    }
    public void setBatches(List<StockBatchJpaEntity> batches) {
        this.batches = batches;
    }
}
