package com.smartparking.exception;

/**
 * Thrown when a parking ticket ID provided by the user does not exist
 * in the system (e.g., during check-out with a wrong ticket ID).
 */
public class TicketNotFoundException extends ParkingLotException {

    public TicketNotFoundException(String message) {
        super(message);
    }
}
