package com.CarRentalII.exception;

/**
 * Unchecked domain exception raised when a rental business rule or validation fails.
 */
public class RentalException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RentalException(String message) {
        super(message);
    }
}
