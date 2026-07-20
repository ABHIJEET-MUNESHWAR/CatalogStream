package com.abhijeet.catalogstream.infrastructure.config;

import com.abhijeet.catalogstream.adapter.out.ai.LlmProductEnricher;
import com.abhijeet.catalogstream.application.enrich.HeuristicProductEnricher;
import com.abhijeet.catalogstream.application.port.out.ProductEnricherPort;
import com.abhijeet.catalogstream.infrastructure.resilience.ResilienceFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Wires the product-enrichment seam. By default the deterministic heuristic enricher is used;
 * enabling {@code catalogstream.ai.enabled} swaps in the LLM-backed enricher, which itself falls
 * back to the heuristic on any failure. The GenAI feature is thus toggled per environment with
 * zero risk to the ingestion path.
 */
@Configuration
public class EnricherConfig {

    @Bean
    public HeuristicProductEnricher heuristicProductEnricher() {
        return new HeuristicProductEnricher();
    }

    @Bean
    public ProductEnricherPort productEnricherPort(
            HeuristicProductEnricher heuristic,
            ResilienceFacade resilience,
            @Value("${catalogstream.ai.enabled:false}") boolean aiEnabled,
            @Value("${catalogstream.ai.base-url:http://localhost:11434}") String baseUrl,
            @Value("${catalogstream.ai.model:llama3}") String model) {
        if (!aiEnabled) {
            return heuristic;
        }
        RestClient restClient = RestClient.builder().baseUrl(baseUrl).build();
        return new LlmProductEnricher(restClient, model, heuristic, resilience);
    }
}
