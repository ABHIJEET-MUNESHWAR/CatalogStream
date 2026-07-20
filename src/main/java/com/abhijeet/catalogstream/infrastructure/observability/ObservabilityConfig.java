package com.abhijeet.catalogstream.infrastructure.observability;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.config.MeterFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.micrometer.metrics.autoconfigure.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Tags every metric with the service name so dashboards and alerts can slice by application in a
 * multi-service Prometheus. Structured tracing and Prometheus scraping are otherwise wired by
 * Spring Boot's actuator + Micrometer auto-configuration.
 */
@Configuration
public class ObservabilityConfig {

    @Bean
    public MeterRegistryCustomizer<MeterRegistry> commonTags(
            @Value("${spring.application.name:catalogstream}") String applicationName) {
        return registry -> registry.config()
                .meterFilter(MeterFilter.commonTags(Tags.of("service", applicationName)));
    }
}
