package com.abhijeet.catalogstream.application.port.out;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.ProductId;
import java.util.Optional;

/**
 * Outbound port: fast read-through cache for hot catalog lookups.
 */
public interface ProductCache {

    Optional<CanonicalProduct> get(ProductId id);

    void put(CanonicalProduct product);

    void evict(ProductId id);
}
