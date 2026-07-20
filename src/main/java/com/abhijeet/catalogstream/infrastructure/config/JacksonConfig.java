package com.abhijeet.catalogstream.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Provides the Jackson 3 {@link JsonMapper} used for Redis and Kafka payloads. Jackson 3 supports
 * records and {@code java.time} natively, so no extra modules are required.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper.builder().build();
    }
}
