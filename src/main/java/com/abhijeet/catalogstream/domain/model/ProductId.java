package com.abhijeet.catalogstream.domain.model;

/**
 * Canonical, platform-wide product identifier, derived deterministically from a vendor and SKU so
 * the same physical product from the same vendor always maps to one catalog entry.
 *
 * @param value non-blank canonical id
 */
public record ProductId(String value) {

    public ProductId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("product id must not be blank");
        }
    }

    /** Deterministically derives the canonical id from a vendor id and vendor SKU. */
    public static ProductId of(VendorId vendor, Sku sku) {
        return new ProductId(vendor.value() + ":" + sku.value());
    }

    public static ProductId parse(String value) {
        return new ProductId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
