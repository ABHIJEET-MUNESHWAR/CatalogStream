package com.abhijeet.catalogstream.domain.normalize;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.abhijeet.catalogstream.domain.model.AvailabilityStatus;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.NormalizationResult;
import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class NormalizationPipelineTest {

    private final NormalizationPipeline pipeline = NormalizationPipeline.standard();

    private static RawProductFeed feed(String title, long price, long quantity, String category) {
        return new RawProductFeed(
                VendorId.of("acme"), Sku.of("SKU-1"), title, "raw desc", price, "USD",
                quantity, category, Instant.parse("2024-01-01T00:00:00Z"));
    }

    @Test
    void normalizesFeedIntoCanonicalProduct() {
        NormalizationResult result = pipeline.normalize(feed("  Grand   Tour ", 1500, 2, "Tours"));
        CanonicalProduct p = result.product();
        assertThat(p.id().value()).isEqualTo("acme:SKU-1");
        assertThat(p.title()).isEqualTo("Grand Tour");
        assertThat(p.price().amountMinor()).isEqualTo(1500);
        assertThat(p.category()).isEqualTo("experiences");
        assertThat(p.availability()).isEqualTo(AvailabilityStatus.LIMITED);
        assertThat(p.contentHash()).isNotBlank();
    }

    @Test
    void clampsNegativePriceAndQuantity() {
        CanonicalProduct p = pipeline.normalize(feed("Tour", -100, -5, "Tours")).product();
        assertThat(p.price().amountMinor()).isZero();
        assertThat(p.inventory()).isZero();
        assertThat(p.availability()).isEqualTo(AvailabilityStatus.SOLD_OUT);
    }

    @Test
    void contentHashIsStableForSameInput() {
        String h1 = pipeline.normalize(feed("Tour", 1000, 5, "Tours")).product().contentHash();
        String h2 = pipeline.normalize(feed("Tour", 1000, 5, "Tours")).product().contentHash();
        assertThat(h1).isEqualTo(h2);
    }

    @Test
    void contentHashChangesWhenBusinessFieldChanges() {
        String h1 = pipeline.normalize(feed("Tour", 1000, 5, "Tours")).product().contentHash();
        String h2 = pipeline.normalize(feed("Tour", 2000, 5, "Tours")).product().contentHash();
        assertThat(h1).isNotEqualTo(h2);
    }

    @Test
    void exposesStageNamesInOrder() {
        assertThat(pipeline.stageNames()).containsExactly(
                "title-normalization", "price-normalization",
                "inventory-normalization", "category-mapping");
    }

    @Test
    void rejectsEmptyStageList() {
        assertThatThrownBy(() -> new NormalizationPipeline(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
