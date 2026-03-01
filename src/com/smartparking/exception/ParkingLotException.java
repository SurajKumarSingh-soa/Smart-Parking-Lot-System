package com.smartparking.exception;

/**
 * Base exception class for all Smart Parking Lot errors.
 *
 * By extending RuntimeException, callers don't need to explicitly
 * catch it (unchecked exception) — but they can if they want to
 * handle it gracefully.
 *
 * This follows the "Exception Hierarchy" best practice:
 * all specific exceptions will extend THIS class.
 */
public class ParkingLotException extends RuntimeException {

    // Constructor that accepts a descriptive error message
    public ParkingLotException(String message) {
        super(message);
    }

    // Constructor that lets us wrap another exception (for chaining)
    public ParkingLotException(String message, Throwable cause) {
        super(message, cause);
    }
}
