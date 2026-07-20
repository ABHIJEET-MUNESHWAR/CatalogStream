package com.abhijeet.catalogstream.domain.event;

import com.abhijeet.catalogstream.domain.model.AvailabilityStatus;
import com.abhijeet.catalogstream.domain.model.Money;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.time.Instant;

/**
 * Emitted whenever a product is created or materially changed in the canonical catalog.
 *
 * @param productId    canonical product id
 * @param vendorId     owning vendor
 * @param price        current normalized price
 * @param availability current availability status
 * @param created      true if this was a brand-new product (vs. an update)
 * @param occurredAt   event timestamp
 */
public record ProductUpsertedEvent(
        ProductId productId,
        VendorId vendorId,
        Money price,
        AvailabilityStatus availability,
        boolean created,
        Instant occurredAt) implements DomainEvent {

    @Override
    public String type() {
        return "product.upserted";
    }
}
