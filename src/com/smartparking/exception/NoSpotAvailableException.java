package com.smartparking.exception;

/**
 * Thrown when no compatible parking spot is available for a given vehicle type.
 *
 * For example: A bus arrives but all LARGE spots are already occupied.
 */
public class NoSpotAvailableException extends ParkingLotException {

    public NoSpotAvailableException(String message) {
        super(message);
    }
}
