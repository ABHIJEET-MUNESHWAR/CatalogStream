package com.abhijeet.catalogstream.domain.normalize;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;

/**
 * One step in the catalog normalization pipeline. Stages are pure with respect to external state:
 * they only read the raw feed and refine the shared {@link ProductDraft}, appending an audit note.
 */
public interface NormalizationStage {

    /** Stable, human-readable stage name used in logs and metrics. */
    String name();

    /**
     * Applies this stage's transformation to the working draft.
     *
     * @param raw   the immutable source feed item
     * @param draft the mutable working buffer to refine
     */
    void apply(RawProductFeed raw, ProductDraft draft);
}
