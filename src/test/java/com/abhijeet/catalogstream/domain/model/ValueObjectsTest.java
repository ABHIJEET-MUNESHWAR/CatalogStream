package com.abhijeet.catalogstream.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ValueObjectsTest {

    @Test
    void productIdDerivesFromVendorAndSku() {
        ProductId id = ProductId.of(VendorId.of("acme"), Sku.of("SKU-1"));
        assertThat(id.value()).isEqualTo("acme:SKU-1");
        assertThat(ProductId.parse("acme:SKU-1")).isEqualTo(id);
    }

    @Test
    void skuIsTrimmed() {
        assertThat(Sku.of("  A1  ").value()).isEqualTo("A1");
    }

    @Test
    void blankIdentifiersRejected() {
        assertThatThrownBy(() -> VendorId.of(" ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Sku.of("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ProductId(" ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void availabilityDerivedFromQuantity() {
        assertThat(AvailabilityStatus.fromQuantity(-1)).isEqualTo(AvailabilityStatus.UNKNOWN);
        assertThat(AvailabilityStatus.fromQuantity(0)).isEqualTo(AvailabilityStatus.SOLD_OUT);
        assertThat(AvailabilityStatus.fromQuantity(3)).isEqualTo(AvailabilityStatus.LIMITED);
        assertThat(AvailabilityStatus.fromQuantity(5)).isEqualTo(AvailabilityStatus.LIMITED);
        assertThat(AvailabilityStatus.fromQuantity(6)).isEqualTo(AvailabilityStatus.IN_STOCK);
    }

    @Test
    void rawFeedValidatesRequiredFields() {
        assertThatThrownBy(() -> new RawProductFeed(
                null, Sku.of("s"), "t", "d", 100, "USD", 1, "c", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new RawProductFeed(
                VendorId.of("v"), Sku.of("s"), " ", "d", 100, "USD", 1, "c", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rawFeedCanonicalId() {
        RawProductFeed feed = new RawProductFeed(
                VendorId.of("v"), Sku.of("s"), "t", "d", 100, "USD", 1, "c", Instant.now());
        assertThat(feed.canonicalId().value()).isEqualTo("v:s");
    }

    @Test
    void canonicalProductAppliesDefaults() {
        CanonicalProduct p = new CanonicalProduct(
                ProductId.parse("v:s"), VendorId.of("v"), Sku.of("s"), "Title", null,
                Money.ofMinor(100, "USD"), AvailabilityStatus.IN_STOCK, null, 3, "hash",
                Instant.now());
        assertThat(p.description()).isEmpty();
        assertThat(p.category()).isEqualTo("uncategorized");
    }

    @Test
    void canonicalProductRejectsMissingHash() {
        assertThatThrownBy(() -> new CanonicalProduct(
                ProductId.parse("v:s"), VendorId.of("v"), Sku.of("s"), "Title", "d",
                Money.ofMinor(100, "USD"), AvailabilityStatus.IN_STOCK, "c", 3, " ", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sameContentComparesHashes() {
        CanonicalProduct a = product("hash-1");
        CanonicalProduct b = product("hash-1");
        CanonicalProduct c = product("hash-2");
        assertThat(a.sameContentAs(b)).isTrue();
        assertThat(a.sameContentAs(c)).isFalse();
        assertThat(a.sameContentAs(null)).isFalse();
    }

    private static CanonicalProduct product(String hash) {
        return new CanonicalProduct(
                ProductId.parse("v:s"), VendorId.of("v"), Sku.of("s"), "Title", "d",
                Money.ofMinor(100, "USD"), AvailabilityStatus.IN_STOCK, "c", 3, hash, Instant.now());
    }
}
