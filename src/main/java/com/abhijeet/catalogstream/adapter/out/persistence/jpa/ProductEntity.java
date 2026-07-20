package com.abhijeet.catalogstream.adapter.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

/**
 * JPA mapping for a canonical product, persisted to the hash-partitioned {@code product} table.
 * Kept as a plain persistence model mapped to/from the domain {@code CanonicalProduct} by the
 * adapter, so JPA concerns never leak into the domain.
 */
@Entity
@Table(name = "product", indexes = @Index(name = "idx_product_vendor", columnList = "vendor_id"))
public class ProductEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private String id;

    @Column(name = "vendor_id", nullable = false)
    private String vendorId;

    @Column(name = "sku", nullable = false)
    private String sku;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, length = 4000)
    private String description;

    @Column(name = "price_minor", nullable = false)
    private long priceMinor;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "availability", nullable = false, length = 16)
    private String availability;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "inventory", nullable = false)
    private long inventory;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected ProductEntity() {
        // for JPA
    }

    public ProductEntity(String id, String vendorId, String sku, String title, String description,
                         long priceMinor, String currency, String availability, String category,
                         long inventory, String contentHash, Instant updatedAt) {
        this.id = id;
        this.vendorId = vendorId;
        this.sku = sku;
        this.title = title;
        this.description = description;
        this.priceMinor = priceMinor;
        this.currency = currency;
        this.availability = availability;
        this.category = category;
        this.inventory = inventory;
        this.contentHash = contentHash;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getVendorId() {
        return vendorId;
    }

    public String getSku() {
        return sku;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public long getPriceMinor() {
        return priceMinor;
    }

    public String getCurrency() {
        return currency;
    }

    public String getAvailability() {
        return availability;
    }

    public String getCategory() {
        return category;
    }

    public long getInventory() {
        return inventory;
    }

    public String getContentHash() {
        return contentHash;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
