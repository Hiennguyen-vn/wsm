package com.wsm.entity;

import com.wsm.entity.enums.StockEventStatus;
import com.wsm.entity.enums.StockEventType;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stock_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_code", nullable = false, unique = true, length = 100)
    private String referenceCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private StockEventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_warehouse_id")
    private Warehouse fromWarehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_warehouse_id")
    private Warehouse toWarehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_partner_id")
    private Partner fromPartner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_partner_id")
    private Partner toPartner;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private StockEventStatus status = StockEventStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by")
    private User confirmedBy;

    @Column(name = "confirmed_at")
    private OffsetDateTime confirmedAt;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "stockEvent", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StockEventItem> items = new ArrayList<>();

    // Helper methods
    public void addItem(StockEventItem item) {
        items.add(item);
        item.setStockEvent(this);
    }

    public void removeItem(StockEventItem item) {
        items.remove(item);
        item.setStockEvent(null);
    }

    public void confirm(User confirmer) {
        this.status = StockEventStatus.CONFIRMED;
        this.confirmedBy = confirmer;
        this.confirmedAt = OffsetDateTime.now();
    }

    public void cancel() {
        this.status = StockEventStatus.CANCELLED;
    }

    public void complete() {
        this.status = StockEventStatus.COMPLETED;
    }

    public boolean isPending() {
        return this.status == StockEventStatus.PENDING;
    }

    public boolean isConfirmed() {
        return this.status == StockEventStatus.CONFIRMED;
    }
}
