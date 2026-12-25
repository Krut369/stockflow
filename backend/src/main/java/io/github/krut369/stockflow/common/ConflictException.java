package io.github.krut369.stockflow.common;

/** A request that is valid but clashes with the current state, such as a duplicate SKU. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
