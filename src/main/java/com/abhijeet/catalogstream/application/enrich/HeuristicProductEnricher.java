package com.abhijeet.catalogstream.application.enrich;

import com.abhijeet.catalogstream.application.port.out.ProductEnricherPort;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;

/**
 * Deterministic, always-available enricher. Fills a missing product description from the title and
 * category so every catalog entry has usable display and search content. This is the guaranteed
 * fallback behind any AI-backed enricher, keeping enrichment off the critical failure path.
 */
public class HeuristicProductEnricher implements ProductEnricherPort {

    @Override
    public CanonicalProduct enrich(CanonicalProduct product) {
        if (!product.description().isBlank()) {
            return product;
        }
        String synthesized = "%s — a %s experience.".formatted(
                product.title(), product.category().replace('-', ' '));
        return new CanonicalProduct(
                product.id(),
                product.vendorId(),
                product.sku(),
                product.title(),
                synthesized,
                product.price(),
                product.availability(),
                product.category(),
                product.inventory(),
                product.contentHash(),
                product.updatedAt());
    }
}
