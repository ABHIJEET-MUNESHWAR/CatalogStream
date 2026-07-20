package com.abhijeet.catalogstream.domain.model;

/**
 * A vendor's own stock-keeping unit for a product. Trimmed on construction; must be non-blank.
 *
 * @param value non-blank SKU
 */
public record Sku(String value) {

    public Sku {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        value = value.trim();
    }

    public static Sku of(String value) {
        return new Sku(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
