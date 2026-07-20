package com.abhijeet.catalogstream.domain.normalize;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;

/**
 * Sanitizes price: a negative price is a common feed defect and is clamped to zero (flagged), so it
 * never leaks into the canonical catalog as a valid sale price.
 */
public final class PriceNormalizationStage implements NormalizationStage {

    @Override
    public String name() {
        return "price-normalization";
    }

    @Override
    public void apply(RawProductFeed raw, ProductDraft draft) {
        if (draft.priceMinor() < 0) {
            draft.note("negative price clamped to zero");
            draft.priceMinor(0);
        }
    }
}
