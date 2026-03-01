package com.smartparking.model;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;

/**
 * Represents a single physical parking spot in the lot.
 *
 * Key Design Points:
 * - The `status` field (AVAILABLE / OCCUPIED) is changed in a
 * synchronized block to prevent two vehicles from grabbing
 * the same spot at the same time (concurrency safety).
 *
 * SOLID – SRP: This class only describes a spot and manages its status.
 */
public class ParkingSpot {

    private final String spotId; // Unique ID, e.g., "F1-S3"
    private final int floor; // Which floor this spot is on (1, 2, 3...)
    private final int spotNumber; // Spot number on that floor (1, 2, 3...)
    private final SpotSize spotSize; // SMALL, MEDIUM, or LARGE

    // Status can change — 'volatile' ensures all threads see the latest value
    private volatile SpotStatus status;

    public ParkingSpot(String spotId, int floor, int spotNumber, SpotSize spotSize) {
        this.spotId = spotId;
        this.floor = floor;
        this.spotNumber = spotNumber;
        this.spotSize = spotSize;
        this.status = SpotStatus.AVAILABLE; // starts as free
    }

    // --- Synchronized status methods (thread-safe) ---

    /**
     * Marks this spot as OCCUPIED.
     * 'synchronized' ensures only one thread can do this at a time.
     */
    public synchronized void occupy() {
        this.status = SpotStatus.OCCUPIED;
    }

    /**
     * Marks this spot as AVAILABLE again (when a vehicle leaves).
     */
    public synchronized void free() {
        this.status = SpotStatus.AVAILABLE;
    }

    /**
     * Returns true if this spot is currently available.
     */
    public boolean isAvailable() {
        return this.status == SpotStatus.AVAILABLE;
    }

    // --- Getters ---

    public String getSpotId() {
        return spotId;
    }

    public int getFloor() {
        return floor;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public SpotSize getSpotSize() {
        return spotSize;
    }

    public SpotStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("ParkingSpot[id=%s, floor=%d, number=%d, size=%s, status=%s]",
                spotId, floor, spotNumber, spotSize, status);
    }
}
