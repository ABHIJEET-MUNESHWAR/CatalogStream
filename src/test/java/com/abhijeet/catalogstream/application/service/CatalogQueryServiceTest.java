package com.abhijeet.catalogstream.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.abhijeet.catalogstream.application.port.out.ProductCache;
import com.abhijeet.catalogstream.application.port.out.ProductRepository;
import com.abhijeet.catalogstream.domain.exception.ProductNotFoundException;
import com.abhijeet.catalogstream.domain.model.AvailabilityStatus;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.Money;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CatalogQueryServiceTest {

    @Mock
    private ProductRepository repository;
    @Mock
    private ProductCache cache;

    private CatalogQueryService service;

    @BeforeEach
    void setUp() {
        service = new CatalogQueryService(repository, cache);
    }

    private static CanonicalProduct product() {
        return new CanonicalProduct(
                ProductId.parse("v:s"), VendorId.of("v"), Sku.of("s"), "Title", "d",
                Money.ofMinor(100, "USD"), AvailabilityStatus.IN_STOCK, "c", 3, "hash",
                Instant.now());
    }

    @Test
    void servesFromCacheOnHit() {
        ProductId id = ProductId.parse("v:s");
        when(cache.get(id)).thenReturn(Optional.of(product()));

        assertThat(service.product(id)).isNotNull();
        verify(repository, never()).findById(any());
    }

    @Test
    void fallsThroughToRepositoryAndWarmsCache() {
        ProductId id = ProductId.parse("v:s");
        when(cache.get(id)).thenReturn(Optional.empty());
        when(repository.findById(id)).thenReturn(Optional.of(product()));

        assertThat(service.product(id)).isNotNull();
        verify(cache).put(any());
    }

    @Test
    void throwsWhenProductMissing() {
        ProductId id = ProductId.parse("v:s");
        when(cache.get(id)).thenReturn(Optional.empty());
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.product(id))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void byVendorClampsLimit() {
        when(repository.findByVendor(any(), eq(200))).thenReturn(List.of(product()));

        assertThat(service.byVendor(VendorId.of("v"), 9999)).hasSize(1);
        verify(repository).findByVendor(any(), eq(200));
    }
}
