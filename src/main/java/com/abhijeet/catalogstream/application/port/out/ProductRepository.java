package com.abhijeet.catalogstream.application.port.out;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.util.List;
import java.util.Optional;

/**
 * Outbound port: durable, idempotent storage of canonical products.
 */
public interface ProductRepository {

    /** Inserts or updates the product, returning the persisted canonical form. */
    CanonicalProduct save(CanonicalProduct product);

    Optional<CanonicalProduct> findById(ProductId id);

    List<CanonicalProduct> findByVendor(VendorId vendorId, int limit);

    long count();
}
