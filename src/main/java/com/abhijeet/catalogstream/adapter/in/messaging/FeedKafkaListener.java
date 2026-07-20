package com.abhijeet.catalogstream.adapter.in.messaging;

import com.abhijeet.catalogstream.application.port.in.IngestFeedUseCase;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Inbound adapter: consumes vendor-feed items off Kafka and drives the ingest use case. A malformed
 * message is logged and skipped (commit advances) so one poison record cannot wedge the partition;
 * a genuine downstream failure is rethrown so the container's error handler can retry/DLQ it.
 */
@Component
public class FeedKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(FeedKafkaListener.class);

    private final IngestFeedUseCase ingest;
    private final JsonMapper json;

    public FeedKafkaListener(IngestFeedUseCase ingest, JsonMapper json) {
        this.ingest = ingest;
        this.json = json;
    }

    @KafkaListener(
            topics = "${catalogstream.kafka.feed-topic:vendor-feed}",
            groupId = "${catalogstream.kafka.group-id:catalogstream-feed}",
            concurrency = "${catalogstream.kafka.concurrency:4}")
    public void onFeed(String payload) {
        FeedMessage message;
        try {
            message = json.readValue(payload, FeedMessage.class);
        } catch (RuntimeException ex) {
            log.warn("skipping malformed feed payload: {}", ex.getMessage());
            return;
        }
        try {
            ingest.ingest(message.toDomain());
        } catch (IllegalArgumentException ex) {
            log.warn("skipping invalid feed item: {}", ex.getMessage());
        }
    }

    /** Wire-format DTO for an incoming vendor-feed item; decoupled from the domain model. */
    public record FeedMessage(
            String vendorId,
            String sku,
            String title,
            String description,
            long priceMinor,
            String currency,
            long quantity,
            String category,
            Instant receivedAt) {

        RawProductFeed toDomain() {
            return new RawProductFeed(
                    VendorId.of(vendorId),
                    Sku.of(sku),
                    title,
                    description,
                    priceMinor,
                    currency,
                    quantity,
                    category,
                    receivedAt == null ? Instant.now() : receivedAt);
        }
    }
}
