package com.abhijeet.catalogstream.application.service;

import com.abhijeet.catalogstream.application.port.in.IngestFeedUseCase;
import com.abhijeet.catalogstream.application.port.in.IngestionOutcome;
import com.abhijeet.catalogstream.application.port.out.CatalogEventPublisher;
import com.abhijeet.catalogstream.application.port.out.ProductCache;
import com.abhijeet.catalogstream.application.port.out.ProductEnricherPort;
import com.abhijeet.catalogstream.application.port.out.ProductRepository;
import com.abhijeet.catalogstream.domain.event.ProductUpsertedEvent;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.NormalizationResult;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.normalize.NormalizationPipeline;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Instant;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Application service that ingests vendor-feed items into the canonical catalog: normalize →
 * enrich → idempotent upsert → cache → publish. Idempotency is driven by the normalized
 * product's content hash, so re-delivered or unchanged feed items are cheap no-ops.
 */
@Service
public class CatalogIngestionService implements IngestFeedUseCase {

    private static final Logger log = LoggerFactory.getLogger(CatalogIngestionService.class);

    private final ProductRepository repository;
    private final ProductCache cache;
    private final CatalogEventPublisher publisher;
    private final ProductEnricherPort enricher;
    private final NormalizationPipeline pipeline;
    private final Timer ingestTimer;
    private final Counter unchangedCounter;

    public CatalogIngestionService(ProductRepository repository, ProductCache cache,
                                   CatalogEventPublisher publisher, ProductEnricherPort enricher,
                                   MeterRegistry meterRegistry) {
        this.repository = repository;
        this.cache = cache;
        this.publisher = publisher;
        this.enricher = enricher;
        this.pipeline = NormalizationPipeline.standard();
        this.ingestTimer = Timer.builder("catalogstream.feed.ingest")
                .description("time to normalize and upsert one feed item")
                .register(meterRegistry);
        this.unchangedCounter = Counter.builder("catalogstream.feed.unchanged")
                .description("feed items that were unchanged (idempotent no-op)")
                .register(meterRegistry);
    }

    @Override
    public IngestionOutcome ingest(RawProductFeed feed) {
        return ingestTimer.record(() -> doIngest(feed));
    }

    private IngestionOutcome doIngest(RawProductFeed feed) {
        NormalizationResult result = pipeline.normalize(feed);
        CanonicalProduct normalized = enricher.enrich(result.product());

        Optional<CanonicalProduct> existing = repository.findById(normalized.id());
        if (existing.isPresent() && existing.get().sameContentAs(normalized)) {
            unchangedCounter.increment();
            cache.put(existing.get());
            return new IngestionOutcome(existing.get(), IngestionOutcome.Status.UNCHANGED);
        }

        boolean created = existing.isEmpty();
        CanonicalProduct saved = repository.save(normalized);
        cache.put(saved);
        publisher.publish(new ProductUpsertedEvent(
                saved.id(), saved.vendorId(), saved.price(), saved.availability(),
                created, Instant.now()));

        if (log.isDebugEnabled()) {
            log.debug("{} product {} ({} notes)",
                    created ? "created" : "updated", saved.id(), result.notes().size());
        }
        return new IngestionOutcome(saved,
                created ? IngestionOutcome.Status.CREATED : IngestionOutcome.Status.UPDATED);
    }
}
