package com.abhijeet.catalogstream.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the Kafka topics the service owns. Partition counts are set high enough to parallelize
 * feed ingestion across consumers; replication is environment-overridable.
 */
@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic vendorFeedTopic(
            @Value("${catalogstream.kafka.feed-topic:vendor-feed}") String topic,
            @Value("${catalogstream.kafka.partitions:24}") int partitions,
            @Value("${catalogstream.kafka.replicas:1}") short replicas) {
        return TopicBuilder.name(topic).partitions(partitions).replicas(replicas).build();
    }

    @Bean
    public NewTopic productUpsertedTopic(
            @Value("${catalogstream.kafka.upserted-topic:product-upserted}") String topic,
            @Value("${catalogstream.kafka.partitions:24}") int partitions,
            @Value("${catalogstream.kafka.replicas:1}") short replicas) {
        return TopicBuilder.name(topic).partitions(partitions).replicas(replicas).build();
    }
}
