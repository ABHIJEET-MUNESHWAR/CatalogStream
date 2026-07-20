package com.abhijeet.catalogstream.domain.exception;

/**
 * Base type for all catalog domain errors. Unchecked so it can propagate cleanly to the API
 * boundary where it is mapped to a GraphQL error classification.
 */
public abstract class CatalogException extends RuntimeException {

    protected CatalogException(String message) {
        super(message);
    }
}
