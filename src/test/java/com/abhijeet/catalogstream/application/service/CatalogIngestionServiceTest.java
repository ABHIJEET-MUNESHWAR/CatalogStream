package com.abhijeet.catalogstream.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.abhijeet.catalogstream.application.enrich.HeuristicProductEnricher;
import com.abhijeet.catalogstream.application.port.in.IngestionOutcome;
import com.abhijeet.catalogstream.application.port.out.CatalogEventPublisher;
import com.abhijeet.catalogstream.application.port.out.ProductCache;
import com.abhijeet.catalogstream.application.port.out.ProductRepository;
import com.abhijeet.catalogstream.domain.event.ProductUpsertedEvent;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import com.abhijeet.catalogstream.domain.normalize.NormalizationPipeline;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CatalogIngestionServiceTest {

    @Mock
    private ProductRepository repository;
    @Mock
    private ProductCache cache;
    @Mock
    private CatalogEventPublisher publisher;

    private CatalogIngestionService service;

    @BeforeEach
    void setUp() {
        service = new CatalogIngestionService(repository, cache, publisher,
                new HeuristicProductEnricher(), new SimpleMeterRegistry());
    }

    private static RawProductFeed feed(long price, long quantity) {
        return new RawProductFeed(
                VendorId.of("acme"), Sku.of("SKU-1"), "Grand Tour", "desc", price, "USD",
                quantity, "Tours", Instant.parse("2024-01-01T00:00:00Z"));
    }

    @Test
    void createsNewProductAndPublishesEvent() {
        when(repository.findById(any())).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        IngestionOutcome outcome = service.ingest(feed(1500, 3));

        assertThat(outcome.status()).isEqualTo(IngestionOutcome.Status.CREATED);
        verify(repository).save(any());
        verify(cache).put(any());
        ArgumentCaptor<ProductUpsertedEvent> event = ArgumentCaptor.forClass(ProductUpsertedEvent.class);
        verify(publisher).publish(event.capture());
        assertThat(event.getValue().created()).isTrue();
    }

    @Test
    void updatesWhenContentChanged() {
        CanonicalProduct existing = NormalizationPipeline.standard()
                .normalize(feed(1000, 3)).product();
        when(repository.findById(any())).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        IngestionOutcome outcome = service.ingest(feed(2000, 3));

        assertThat(outcome.status()).isEqualTo(IngestionOutcome.Status.UPDATED);
        verify(repository).save(any());
        verify(publisher).publish(any());
    }

    @Test
    void unchangedFeedIsIdempotentNoOp() {
        CanonicalProduct existing = NormalizationPipeline.standard()
                .normalize(feed(1500, 3)).product();
        when(repository.findById(any())).thenReturn(Optional.of(existing));

        IngestionOutcome outcome = service.ingest(feed(1500, 3));

        assertThat(outcome.status()).isEqualTo(IngestionOutcome.Status.UNCHANGED);
        assertThat(outcome.changed()).isFalse();
        verify(repository, never()).save(any());
        verify(publisher, never()).publish(any());
    }
}
