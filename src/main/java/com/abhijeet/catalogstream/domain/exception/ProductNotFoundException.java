package com.abhijeet.catalogstream.domain.exception;

import com.abhijeet.catalogstream.domain.model.ProductId;

/** Raised when a requested product is not present in the catalog. */
public class ProductNotFoundException extends CatalogException {

    public ProductNotFoundException(ProductId id) {
        super("no product found for id " + id);
    }
}
