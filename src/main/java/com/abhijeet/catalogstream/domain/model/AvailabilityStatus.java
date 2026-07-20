package com.abhijeet.catalogstream.domain.model;

/**
 * Canonical availability status derived from a vendor's reported inventory quantity.
 */
public enum AvailabilityStatus {
    IN_STOCK,
    LIMITED,
    SOLD_OUT,
    UNKNOWN;

    /** Thresholds are deliberately simple and pure; tuning lives in the normalization stage. */
    public static AvailabilityStatus fromQuantity(long quantity) {
        if (quantity < 0) {
            return UNKNOWN;
        }
        if (quantity == 0) {
            return SOLD_OUT;
        }
        return quantity <= 5 ? LIMITED : IN_STOCK;
    }
}
