package com.abhijeet.catalogstream.domain.normalize;

import static org.assertj.core.api.Assertions.assertThat;

import com.abhijeet.catalogstream.domain.model.RawProductFeed;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class NormalizationStagesTest {

    private static final RawProductFeed RAW = new RawProductFeed(
            VendorId.of("v"), Sku.of("s"), "t", "d", 100, "USD", 3, "c", Instant.now());

    private static ProductDraft draft(String title, long price, String category, long quantity) {
        return new ProductDraft(title, "d", price, category, quantity);
    }

    @Test
    void titleTrimsAndCollapsesWhitespace() {
        ProductDraft d = draft("  Sunset   Cruise  ", 100, "c", 1);
        new TitleNormalizationStage().apply(RAW, d);
        assertThat(d.title()).isEqualTo("Sunset Cruise");
        assertThat(d.notes()).isNotEmpty();
    }

    @Test
    void titleTruncatesToMax() {
        ProductDraft d = draft("x".repeat(200), 100, "c", 1);
        new TitleNormalizationStage().apply(RAW, d);
        assertThat(d.title()).hasSize(160);
        assertThat(d.notes()).anyMatch(n -> n.contains("truncated"));
    }

    @Test
    void priceClampsNegativeToZero() {
        ProductDraft d = draft("t", -50, "c", 1);
        new PriceNormalizationStage().apply(RAW, d);
        assertThat(d.priceMinor()).isZero();
        assertThat(d.notes()).anyMatch(n -> n.contains("negative price"));
    }

    @Test
    void priceLeavesNonNegativeUnchanged() {
        ProductDraft d = draft("t", 100, "c", 1);
        new PriceNormalizationStage().apply(RAW, d);
        assertThat(d.priceMinor()).isEqualTo(100);
    }

    @Test
    void inventoryClampsNegativeToZero() {
        ProductDraft d = draft("t", 100, "c", -3);
        new InventoryNormalizationStage().apply(RAW, d);
        assertThat(d.quantity()).isZero();
    }

    @Test
    void categoryMapsKnownLabel() {
        ProductDraft d = draft("t", 100, "Tours", 1);
        new CategoryMappingStage().apply(RAW, d);
        assertThat(d.category()).isEqualTo("experiences");
    }

    @Test
    void categorySlugNormalizesUnknownLabel() {
        ProductDraft d = draft("t", 100, "Wine & Dine!", 1);
        new CategoryMappingStage().apply(RAW, d);
        assertThat(d.category()).isEqualTo("wine-dine");
    }

    @Test
    void categoryDefaultsWhenBlank() {
        ProductDraft d = draft("t", 100, "  ", 1);
        new CategoryMappingStage().apply(RAW, d);
        assertThat(d.category()).isEqualTo("uncategorized");
    }

    @Test
    void stagesExposeNames() {
        assertThat(new TitleNormalizationStage().name()).isEqualTo("title-normalization");
        assertThat(new PriceNormalizationStage().name()).isEqualTo("price-normalization");
        assertThat(new InventoryNormalizationStage().name()).isEqualTo("inventory-normalization");
        assertThat(new CategoryMappingStage().name()).isEqualTo("category-mapping");
    }
}
