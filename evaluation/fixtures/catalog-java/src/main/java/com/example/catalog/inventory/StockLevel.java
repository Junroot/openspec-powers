package com.example.catalog.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_levels")
public class StockLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long warehouseId;
    private Long itemId;
    private int onHand;
    private int reserved;

    protected StockLevel() {
    }

    public StockLevel(Long warehouseId, Long itemId, int onHand, int reserved) {
        this.warehouseId = warehouseId;
        this.itemId = itemId;
        this.onHand = onHand;
        this.reserved = reserved;
    }

    public Long getId() {
        return id;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public Long getItemId() {
        return itemId;
    }

    public int getOnHand() {
        return onHand;
    }

    public int getReserved() {
        return reserved;
    }

    public void adjust(int delta) {
        this.onHand += delta;
    }

    public boolean normalize() {
        int fixedOnHand = Math.max(onHand, 0);
        int fixedReserved = Math.min(Math.max(reserved, 0), fixedOnHand);
        boolean changed = fixedOnHand != onHand || fixedReserved != reserved;
        this.onHand = fixedOnHand;
        this.reserved = fixedReserved;
        return changed;
    }
}
