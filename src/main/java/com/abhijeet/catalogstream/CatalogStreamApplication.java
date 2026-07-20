package com.abhijeet.catalogstream;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point for CatalogStream — a high-throughput ingestion service that normalizes vendor
 * product feeds into a canonical catalog schema, caches hot reads, and publishes change events.
 */
@SpringBootApplication
@EnableKafka
@EnableAsync
public class CatalogStreamApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogStreamApplication.class, args);
    }
}
