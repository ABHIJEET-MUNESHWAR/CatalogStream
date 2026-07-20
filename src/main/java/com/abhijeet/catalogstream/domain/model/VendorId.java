package com.abhijeet.catalogstream.domain.model;

/**
 * Identifier of a vendor whose feed is ingested into the catalog.
 *
 * @param value non-blank vendor id
 */
public record VendorId(String value) {

    public VendorId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("vendor id must not be blank");
        }
    }

    public static VendorId of(String value) {
        return new VendorId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
