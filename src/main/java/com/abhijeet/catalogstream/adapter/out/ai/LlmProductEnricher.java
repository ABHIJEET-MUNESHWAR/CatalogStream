package com.abhijeet.catalogstream.adapter.out.ai;

import com.abhijeet.catalogstream.application.port.out.ProductEnricherPort;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.infrastructure.resilience.ResilienceFacade;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

/**
 * Generative-AI enricher that asks an LLM to write a customer-facing product description, guarded
 * by the {@link ResilienceFacade} (timeout + retry + circuit breaker). If the model is slow,
 * errors, or the breaker is open, it transparently falls back to the deterministic
 * {@link com.abhijeet.catalogstream.application.enrich.HeuristicProductEnricher}, so enrichment is
 * always available and ingestion never blocks on a third-party model.
 */
public class LlmProductEnricher implements ProductEnricherPort {

    private static final Logger log = LoggerFactory.getLogger(LlmProductEnricher.class);

    private final RestClient restClient;
    private final String model;
    private final ProductEnricherPort fallback;
    private final ResilienceFacade resilience;

    public LlmProductEnricher(RestClient restClient, String model, ProductEnricherPort fallback,
                              ResilienceFacade resilience) {
        this.restClient = restClient;
        this.model = model;
        this.fallback = fallback;
        this.resilience = resilience;
    }

    @Override
    public CanonicalProduct enrich(CanonicalProduct product) {
        if (!product.description().isBlank()) {
            return product;
        }
        try {
            return resilience.execute("llm-enricher", Duration.ofMillis(800),
                    () -> callModel(product), () -> fallback.enrich(product));
        } catch (RuntimeException ex) {
            log.warn("LLM enricher unavailable, using heuristic fallback: {}", ex.getMessage());
            return fallback.enrich(product);
        }
    }

    private CanonicalProduct callModel(CanonicalProduct product) {
        CompletionResponse response = restClient.post()
                .uri("/v1/chat/completions")
                .body(new CompletionRequest(model, buildPrompt(product)))
                .retrieve()
                .body(CompletionResponse.class);
        if (response == null || response.text() == null || response.text().isBlank()) {
            return fallback.enrich(product);
        }
        return withDescription(product, response.text().strip());
    }

    private String buildPrompt(CanonicalProduct product) {
        return "Write a concise, appealing one-sentence description for the experience titled \""
                + product.title() + "\" in the category "
                + product.category().replace('-', ' ') + ".";
    }

    private static CanonicalProduct withDescription(CanonicalProduct p, String description) {
        return new CanonicalProduct(
                p.id(), p.vendorId(), p.sku(), p.title(), description, p.price(),
                p.availability(), p.category(), p.inventory(), p.contentHash(), p.updatedAt());
    }

    /** Minimal request/response DTOs; shape kept provider-agnostic. */
    public record CompletionRequest(String model, String prompt) {
    }

    public record CompletionResponse(String text) {
    }
}
