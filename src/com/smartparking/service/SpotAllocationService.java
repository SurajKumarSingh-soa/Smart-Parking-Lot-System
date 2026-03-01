package com.smartparking.service;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.NoSpotAvailableException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.repository.ParkingSpotRepository;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Handles the logic of assigning a parking spot to a vehicle.
 *
 * Why ReentrantLock?
 * The "check-then-act" pattern is dangerous in concurrent systems:
 * Thread A checks → spot X is available
 * Thread B checks → spot X is available (same spot!)
 * Thread A occupies spot X
 * Thread B also tries to occupy spot X ← BUG!
 *
 * By wrapping the check + occupy in a lock, only ONE thread
 * can execute the allocation at a time — eliminating the race condition.
 *
 * SOLID – SRP: This class ONLY allocates spots. It doesn't create tickets
 * or calculate fees — those are in other services.
 *
 * SOLID – OCP: New vehicle types can be added by updating only
 * `getRequiredSpotSize()` — nothing else changes.
 */
public class SpotAllocationService {

    private final ParkingSpotRepository spotRepository;

    // The lock object — only one thread can hold it at a time
    private final ReentrantLock allocationLock = new ReentrantLock();

    // Constructor — we inject the repository (Dependency Injection)
    public SpotAllocationService(ParkingSpotRepository spotRepository) {
        this.spotRepository = spotRepository;
    }

    /**
     * Maps a VehicleType to the SpotSize it needs.
     *
     * This follows the Open/Closed principle — if we add a new vehicle
     * type (e.g., TRUCK), we just add one more case here.
     *
     * @param vehicleType the type of vehicle
     * @return the required spot size
     */
    public SpotSize getRequiredSpotSize(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return SpotSize.SMALL;
            case CAR:
                return SpotSize.MEDIUM;
            case BUS:
                return SpotSize.LARGE;
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        }
    }

    /**
     * Finds and allocates the best available spot for a vehicle.
     *
     * Steps:
     * 1. Lock — prevent other threads from allocating simultaneously
     * 2. Find available spots of the required size (sorted by floor → number)
     * 3. Pick the first one (nearest available)
     * 4. Mark it as OCCUPIED
     * 5. Unlock — let other threads proceed
     *
     * @param vehicleType the type of vehicle needing a spot
     * @return the allocated ParkingSpot
     * @throws NoSpotAvailableException if no free spot exists for this vehicle type
     */
    public ParkingSpot allocateSpot(VehicleType vehicleType) {
        SpotSize required = getRequiredSpotSize(vehicleType);

        allocationLock.lock(); // 🔒 Only one thread enters this critical section
        try {
            // Find all available spots of the right size
            List<ParkingSpot> availableSpots = spotRepository.findAvailableBySize(required);

            if (availableSpots.isEmpty()) {
                throw new NoSpotAvailableException(
                        "No " + required + " spot available for " + vehicleType + ".");
            }

            // Pick the nearest available spot (already sorted: floor 1 first, then spot 1)
            ParkingSpot selectedSpot = availableSpots.get(0);

            // Mark it as occupied — now it's reserved for this vehicle
            selectedSpot.occupy();

            return selectedSpot;

        } finally {
            allocationLock.unlock(); // 🔓 Always release the lock, even if an error occurs
        }
    }

    /**
     * Releases a spot when a vehicle checks out.
     *
     * @param spot the spot to free up
     */
    public void releaseSpot(ParkingSpot spot) {
        spot.free(); // marks as AVAILABLE again
    }
}
