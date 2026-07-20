package com.abhijeet.catalogstream.domain.model;

import java.time.Instant;

/**
 * A raw product record exactly as received from a vendor feed, before normalization. Fields are
 * intentionally loose (nullable text, arbitrary category strings, possibly-negative price) because
 * feeds are messy; the normalization pipeline is responsible for cleaning this into a
 * {@link CanonicalProduct}.
 *
 * @param vendorId    vendor that produced the feed item
 * @param sku         vendor SKU
 * @param title       raw title (may contain extra whitespace / casing noise)
 * @param description raw description (nullable)
 * @param priceMinor  raw price in minor units (may be negative / zero)
 * @param currency    ISO-4217 currency code
 * @param quantity    reported quantity (may be negative to signal "unknown")
 * @param category    raw vendor category label (nullable)
 * @param receivedAt  ingestion timestamp
 */
public record RawProductFeed(
        VendorId vendorId,
        Sku sku,
        String title,
        String description,
        long priceMinor,
        String currency,
        long quantity,
        String category,
        Instant receivedAt) {

    public RawProductFeed {
        if (vendorId == null) {
            throw new IllegalArgumentException("vendorId is required");
        }
        if (sku == null) {
            throw new IllegalArgumentException("sku is required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (currency == null || currency.length() != 3) {
            throw new IllegalArgumentException("currency must be a 3-letter ISO-4217 code");
        }
        if (receivedAt == null) {
            throw new IllegalArgumentException("receivedAt is required");
        }
    }

    public ProductId canonicalId() {
        return ProductId.of(vendorId, sku);
    }
}
