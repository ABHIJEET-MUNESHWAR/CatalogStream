package com.abhijeet.catalogstream.application.port.in;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;

/**
 * Inbound port: ingest a single raw vendor-feed item into the canonical catalog.
 */
public interface IngestFeedUseCase {

    /**
     * Normalizes and idempotently upserts the feed item.
     *
     * @param feed the raw vendor feed item
     * @return the outcome of the ingestion (created / updated / unchanged)
     */
    IngestionOutcome ingest(RawProductFeed feed);
}
