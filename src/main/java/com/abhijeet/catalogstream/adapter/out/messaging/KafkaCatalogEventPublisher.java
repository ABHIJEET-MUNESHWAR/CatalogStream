package com.abhijeet.catalogstream.adapter.out.messaging;

import com.abhijeet.catalogstream.application.port.out.CatalogEventPublisher;
import com.abhijeet.catalogstream.domain.event.DomainEvent;
import com.abhijeet.catalogstream.domain.event.ProductUpsertedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Publishes catalog {@link DomainEvent}s to Kafka. Serialization and send are wrapped so a broker
 * hiccup is logged and dropped rather than propagated into the ingestion path — ingestion must not
 * fail because the event bus is unavailable (the state is reconstructable from the store).
 */
@Component
public class KafkaCatalogEventPublisher implements CatalogEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaCatalogEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final String topic;

    public KafkaCatalogEventPublisher(
            KafkaTemplate<String, String> kafka,
            JsonMapper json,
            @Value("${catalogstream.kafka.upserted-topic:product-upserted}") String topic) {
        this.kafka = kafka;
        this.json = json;
        this.topic = topic;
    }

    @Override
    public void publish(DomainEvent event) {
        String key = keyOf(event);
        try {
            String payload = json.writeValueAsString(event);
            kafka.send(topic, key, payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("failed to publish {} for {}: {}",
                                    event.type(), key, ex.getMessage());
                        }
                    });
        } catch (RuntimeException ex) {
            log.warn("failed to serialize {} for {}: {}", event.type(), key, ex.getMessage());
        }
    }

    private static String keyOf(DomainEvent event) {
        return event instanceof ProductUpsertedEvent e ? e.productId().value() : event.type();
    }
}
