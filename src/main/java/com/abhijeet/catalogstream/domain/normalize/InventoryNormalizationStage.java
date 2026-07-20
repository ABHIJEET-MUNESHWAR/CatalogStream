package com.abhijeet.catalogstream.domain.normalize;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;

/**
 * Normalizes inventory quantity: a negative quantity signals "unknown" and is clamped to zero so
 * downstream availability derivation and storage stay well-defined.
 */
public final class InventoryNormalizationStage implements NormalizationStage {

    @Override
    public String name() {
        return "inventory-normalization";
    }

    @Override
    public void apply(RawProductFeed raw, ProductDraft draft) {
        if (draft.quantity() < 0) {
            draft.note("unknown quantity normalized to zero");
            draft.quantity(0);
        }
    }
}
