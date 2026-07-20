package com.abhijeet.catalogstream.application.port.in;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;

/**
 * Result of ingesting one feed item, distinguishing the three idempotent outcomes so callers can
 * meter throughput and change rates.
 *
 * @param product the resulting canonical product
 * @param status  whether it was created, updated, or unchanged
 */
public record IngestionOutcome(CanonicalProduct product, Status status) {

    public enum Status {
        CREATED,
        UPDATED,
        UNCHANGED
    }

    public boolean changed() {
        return status != Status.UNCHANGED;
    }
}
