package com.abhijeet.catalogstream.domain.exception;

/** Raised when a vendor feed item is structurally invalid and cannot be normalized. */
public class InvalidFeedException extends CatalogException {

    public InvalidFeedException(String message) {
        super(message);
    }
}
