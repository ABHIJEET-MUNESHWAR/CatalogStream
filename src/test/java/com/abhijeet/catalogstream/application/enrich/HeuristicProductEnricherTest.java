package com.abhijeet.catalogstream.application.enrich;

import static org.assertj.core.api.Assertions.assertThat;

import com.abhijeet.catalogstream.domain.model.AvailabilityStatus;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.Money;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HeuristicProductEnricherTest {

    private final HeuristicProductEnricher enricher = new HeuristicProductEnricher();

    private static CanonicalProduct product(String description) {
        return new CanonicalProduct(
                ProductId.parse("v:s"), VendorId.of("v"), Sku.of("s"), "Sunset Cruise", description,
                Money.ofMinor(100, "USD"), AvailabilityStatus.IN_STOCK, "day-trips", 3, "hash",
                Instant.now());
    }

    @Test
    void fillsMissingDescriptionFromTitleAndCategory() {
        CanonicalProduct enriched = enricher.enrich(product(""));
        assertThat(enriched.description()).contains("Sunset Cruise").contains("day trips");
    }

    @Test
    void preservesExistingDescription() {
        CanonicalProduct original = product("A curated experience.");
        assertThat(enricher.enrich(original)).isSameAs(original);
    }
}
