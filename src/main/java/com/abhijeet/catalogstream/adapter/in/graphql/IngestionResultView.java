package com.abhijeet.catalogstream.adapter.in.graphql;

import com.abhijeet.catalogstream.application.port.in.IngestionOutcome;

/**
 * GraphQL projection of an {@link IngestionOutcome}, returning the resulting product together with
 * whether it was created, updated, or an idempotent no-op.
 */
public record IngestionResultView(String status, boolean changed, ProductView product) {

    public static IngestionResultView from(IngestionOutcome outcome) {
        return new IngestionResultView(
                outcome.status().name(),
                outcome.changed(),
                ProductView.from(outcome.product()));
    }
}
