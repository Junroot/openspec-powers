package com.example.catalog.item;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "catalog_items")
public class Item {

    @Id
    private Long id;
    private String name;
    @Column(name = "price_cents")
    private long priceCents;
    @Column(name = "updated_at")
    private Instant updatedAt;
    @Column(name = "category_id")
    private Long categoryId;

    protected Item() {
    }

    public Item(Long id, String name, long priceCents, Instant updatedAt) {
        this(id, name, priceCents, updatedAt, null);
    }

    public Item(Long id, String name, long priceCents, Instant updatedAt, Long categoryId) {
        this.id = id;
        this.name = name;
        this.priceCents = priceCents;
        this.updatedAt = updatedAt;
        this.categoryId = categoryId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void change(String name, long priceCents, Instant updatedAt) {
        this.name = name;
        this.priceCents = priceCents;
        this.updatedAt = updatedAt;
    }
}
