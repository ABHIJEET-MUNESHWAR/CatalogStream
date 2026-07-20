package com.abhijeet.catalogstream.application.service;

import com.abhijeet.catalogstream.application.port.in.QueryCatalogUseCase;
import com.abhijeet.catalogstream.application.port.out.ProductCache;
import com.abhijeet.catalogstream.application.port.out.ProductRepository;
import com.abhijeet.catalogstream.domain.exception.ProductNotFoundException;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Read-side application service: serves catalog reads from the cache, falling through to the
 * durable repository on a miss and warming the cache for subsequent lookups.
 */
@Service
public class CatalogQueryService implements QueryCatalogUseCase {

    private static final int MAX_LIMIT = 200;

    private final ProductRepository repository;
    private final ProductCache cache;

    public CatalogQueryService(ProductRepository repository, ProductCache cache) {
        this.repository = repository;
        this.cache = cache;
    }

    @Override
    public CanonicalProduct product(ProductId id) {
        return cache.get(id).orElseGet(() -> {
            CanonicalProduct found = repository.findById(id)
                    .orElseThrow(() -> new ProductNotFoundException(id));
            cache.put(found);
            return found;
        });
    }

    @Override
    public List<CanonicalProduct> byVendor(VendorId vendorId, int limit) {
        int bounded = Math.clamp(limit, 1, MAX_LIMIT);
        return repository.findByVendor(vendorId, bounded);
    }
}
