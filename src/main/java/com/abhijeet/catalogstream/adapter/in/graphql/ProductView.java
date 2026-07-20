package com.abhijeet.catalogstream.adapter.in.graphql;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;

/**
 * GraphQL projection of a {@link CanonicalProduct}, exposing major-unit price. Kept separate from
 * the domain model so the API contract can evolve independently.
 */
public record ProductView(
        String id,
        String vendorId,
        String sku,
        String title,
        String description,
        double price,
        String currency,
        String availability,
        String category,
        long inventory,
        String contentHash,
        String updatedAt) {

    public static ProductView from(CanonicalProduct p) {
        return new ProductView(
                p.id().value(),
                p.vendorId().value(),
                p.sku().value(),
                p.title(),
                p.description(),
                p.price().toMajor(),
                p.price().currency(),
                p.availability().name(),
                p.category(),
                p.inventory(),
                p.contentHash(),
                p.updatedAt().toString());
    }
}
