package com.shopwave.exception;

public class InventoryReservationFailedException extends RuntimeException {

    public InventoryReservationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
