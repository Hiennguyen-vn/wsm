package com.wsm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "inventory_ledger")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_event_id", nullable = false)
    private StockEvent stockEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_event_item_id")
    private StockEventItem stockEventItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "qty_in", nullable = false, precision = 15, scale = 3)
    @Builder.Default
    private BigDecimal qtyIn = BigDecimal.ZERO;

    @Column(name = "qty_out", nullable = false, precision = 15, scale = 3)
    @Builder.Default
    private BigDecimal qtyOut = BigDecimal.ZERO;

    @Column(name = "unit_cost", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "posted_at", nullable = false)
    @Builder.Default
    private OffsetDateTime postedAt = OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by", nullable = false)
    private User postedBy;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Get net quantity change
    public BigDecimal getNetQty() {
        return qtyIn.subtract(qtyOut);
    }
}
