package com.abhijeet.catalogstream.adapter.out.persistence.jpa;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for {@link ProductEntity}. */
public interface ProductJpaRepository extends JpaRepository<ProductEntity, String> {

    List<ProductEntity> findByVendorIdOrderByUpdatedAtDesc(String vendorId, Limit limit);
}
