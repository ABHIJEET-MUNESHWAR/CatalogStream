package com.abhijeet.catalogstream.domain.model;

import java.util.List;

/**
 * Outcome of normalizing a {@link RawProductFeed}: the canonical product plus the ordered list of
 * normalization notes (what each stage changed or flagged). The trail makes ingestion auditable.
 *
 * @param product the normalized product
 * @param notes   human-readable notes recorded by pipeline stages
 */
public record NormalizationResult(CanonicalProduct product, List<String> notes) {

    public NormalizationResult {
        if (product == null) {
            throw new IllegalArgumentException("product is required");
        }
        notes = List.copyOf(notes == null ? List.of() : notes);
    }

    public ProductId productId() {
        return product.id();
    }
}
