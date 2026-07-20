package com.abhijeet.catalogstream.application.port.in;

import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.util.List;

/**
 * Inbound port: read-side queries over the canonical catalog.
 */
public interface QueryCatalogUseCase {

    /** Returns the product for the given id, or throws if absent. */
    CanonicalProduct product(ProductId id);

    /** Lists products for a vendor, newest-updated first, bounded by {@code limit}. */
    List<CanonicalProduct> byVendor(VendorId vendorId, int limit);
}
