package com.abhijeet.catalogstream.adapter.out.persistence.jpa;

import com.abhijeet.catalogstream.application.port.out.ProductRepository;
import com.abhijeet.catalogstream.domain.model.AvailabilityStatus;
import com.abhijeet.catalogstream.domain.model.CanonicalProduct;
import com.abhijeet.catalogstream.domain.model.Money;
import com.abhijeet.catalogstream.domain.model.ProductId;
import com.abhijeet.catalogstream.domain.model.Sku;
import com.abhijeet.catalogstream.domain.model.VendorId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;

/**
 * Outbound adapter implementing {@link ProductRepository} on top of Spring Data JPA. Translates
 * between the persistence entity and the domain aggregate so neither side depends on the other.
 */
@Repository
public class JpaProductRepository implements ProductRepository {

    private final ProductJpaRepository jpa;

    public JpaProductRepository(ProductJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public CanonicalProduct save(CanonicalProduct product) {
        jpa.save(toEntity(product));
        return product;
    }

    @Override
    public Optional<CanonicalProduct> findById(ProductId id) {
        return jpa.findById(id.value()).map(JpaProductRepository::toDomain);
    }

    @Override
    public List<CanonicalProduct> findByVendor(VendorId vendorId, int limit) {
        return jpa.findByVendorIdOrderByUpdatedAtDesc(vendorId.value(), Limit.of(limit)).stream()
                .map(JpaProductRepository::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return jpa.count();
    }

    private static ProductEntity toEntity(CanonicalProduct p) {
        return new ProductEntity(
                p.id().value(),
                p.vendorId().value(),
                p.sku().value(),
                p.title(),
                p.description(),
                p.price().amountMinor(),
                p.price().currency(),
                p.availability().name(),
                p.category(),
                p.inventory(),
                p.contentHash(),
                p.updatedAt());
    }

    private static CanonicalProduct toDomain(ProductEntity e) {
        return new CanonicalProduct(
                ProductId.parse(e.getId()),
                VendorId.of(e.getVendorId()),
                Sku.of(e.getSku()),
                e.getTitle(),
                e.getDescription(),
                Money.ofMinor(e.getPriceMinor(), e.getCurrency()),
                AvailabilityStatus.valueOf(e.getAvailability()),
                e.getCategory(),
                e.getInventory(),
                e.getContentHash(),
                e.getUpdatedAt());
    }
}
