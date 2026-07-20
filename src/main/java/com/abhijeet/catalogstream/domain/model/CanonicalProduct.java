package com.abhijeet.catalogstream.domain.model;

import java.time.Instant;

/**
 * A fully normalized, canonical catalog product. Immutable; produced by the normalization pipeline
 * from a {@link RawProductFeed}. The {@code contentHash} is a stable fingerprint of the
 * business-meaningful fields and drives idempotent upserts and change detection.
 *
 * @param id           canonical product id
 * @param vendorId     owning vendor
 * @param sku          vendor SKU
 * @param title        cleaned title
 * @param description  cleaned description (never null; empty if absent)
 * @param price        normalized, non-negative price
 * @param availability derived availability status
 * @param category     canonical category
 * @param inventory    non-negative inventory count (0 if unknown/sold out)
 * @param contentHash  stable fingerprint used for dedup / change detection
 * @param updatedAt    normalization timestamp
 */
public record CanonicalProduct(
        ProductId id,
        VendorId vendorId,
        Sku sku,
        String title,
        String description,
        Money price,
        AvailabilityStatus availability,
        String category,
        long inventory,
        String contentHash,
        Instant updatedAt) {

    public CanonicalProduct {
        if (id == null || vendorId == null || sku == null || price == null
                || availability == null || updatedAt == null) {
            throw new IllegalArgumentException("all canonical product fields are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (inventory < 0) {
            throw new IllegalArgumentException("inventory must not be negative");
        }
        if (description == null) {
            description = "";
        }
        if (category == null || category.isBlank()) {
            category = "uncategorized";
        }
        if (contentHash == null || contentHash.isBlank()) {
            throw new IllegalArgumentException("contentHash is required");
        }
    }

    /** Two products are considered materially equal when their content fingerprints match. */
    public boolean sameContentAs(CanonicalProduct other) {
        return other != null && contentHash.equals(other.contentHash);
    }
}
