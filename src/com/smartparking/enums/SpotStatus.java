package com.smartparking.enums;

/**
 * Represents whether a parking spot is currently free or taken.
 *
 * AVAILABLE → the spot is empty and can be assigned to a new vehicle
 * OCCUPIED  → a vehicle is currently parked in this spot
 */
public enum SpotStatus {
    AVAILABLE,
    OCCUPIED
}
