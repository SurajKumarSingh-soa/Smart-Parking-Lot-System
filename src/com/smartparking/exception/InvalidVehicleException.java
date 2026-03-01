package com.smartparking.exception;

/**
 * Thrown when the vehicle's data is invalid.
 *
 * For example: an empty or null license plate is provided.
 */
public class InvalidVehicleException extends ParkingLotException {

    public InvalidVehicleException(String message) {
        super(message);
    }
}
