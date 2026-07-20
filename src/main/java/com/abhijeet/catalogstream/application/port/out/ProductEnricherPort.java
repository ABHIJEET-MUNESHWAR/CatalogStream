package com.abhijeet.catalogstream.application.port.out;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;

/**
 * Outbound port and GenAI seam: enriches a canonical product with derived content (e.g. a filled-in
 * description or search tags). Implementations MUST be resilient — the contract guarantees a usable
 * product is always returned, degrading to a deterministic heuristic when an AI backend is
 * unavailable, so enrichment is never on the critical failure path of ingestion.
 */
public interface ProductEnricherPort {

    /**
     * Returns an enriched copy of the product, or the input unchanged if no enrichment applies.
     *
     * @param product the normalized product
     * @return an enriched (or unchanged) product; never null
     */
    CanonicalProduct enrich(CanonicalProduct product);
}
