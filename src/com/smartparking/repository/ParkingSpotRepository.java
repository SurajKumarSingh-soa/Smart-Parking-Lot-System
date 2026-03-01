package com.smartparking.repository;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;
import com.smartparking.model.ParkingSpot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for ParkingSpot — stores and retrieves spot data from memory.
 *
 * Why ConcurrentHashMap?
 * A regular HashMap is NOT thread-safe. If two vehicles arrive at the
 * exact same time and both try to read/write the map, data can get
 * corrupted. ConcurrentHashMap handles this automatically by using
 * internal locking, so multiple threads can safely access it.
 *
 * SOLID – SRP: This class ONLY deals with storing and fetching spots.
 * It doesn't decide which spot to assign (that's the service's job).
 *
 * SOLID – OCP: If we ever want to change storage (e.g., a real database),
 * we only change this class — nothing else changes.
 */
public class ParkingSpotRepository {

    // In-memory storage: spotId → ParkingSpot
    private final ConcurrentHashMap<String, ParkingSpot> spotStorage = new ConcurrentHashMap<>();

    /**
     * Saves (or overwrites) a parking spot in the storage.
     *
     * @param spot the ParkingSpot to save
     */
    public void save(ParkingSpot spot) {
        spotStorage.put(spot.getSpotId(), spot);
    }

    /**
     * Finds a spot by its ID.
     *
     * Returns an Optional — this is Java's way of saying "the spot
     * might or might not exist." The caller must check before using it.
     *
     * @param spotId the ID to look up
     * @return Optional containing the spot, or empty if not found
     */
    public Optional<ParkingSpot> findById(String spotId) {
        return Optional.ofNullable(spotStorage.get(spotId));
    }

    /**
     * Returns ALL parking spots in the system.
     *
     * @return a new list of all spots (safe copy — not the original map)
     */
    public List<ParkingSpot> findAll() {
        return new ArrayList<>(spotStorage.values());
    }

    /**
     * Returns all spots that match a specific size AND are currently available.
     *
     * This is the key query for spot allocation — "find me a free MEDIUM spot".
     *
     * @param size the required spot size
     * @return list of available spots of that size, sorted by floor then number
     */
    public List<ParkingSpot> findAvailableBySize(SpotSize size) {
        return spotStorage.values().stream()
                .filter(spot -> spot.getSpotSize() == size) // right size?
                .filter(ParkingSpot::isAvailable) // free?
                .sorted((a, b) -> { // sort: floor first, then number
                    if (a.getFloor() != b.getFloor()) {
                        return Integer.compare(a.getFloor(), b.getFloor());
                    }
                    return Integer.compare(a.getSpotNumber(), b.getSpotNumber());
                })
                .collect(Collectors.toList());
    }

    /**
     * Returns how many spots of each size are available.
     * Used to show the driver availability info before they park.
     *
     * @param size spot size to count
     * @return count of available spots of that size
     */
    public long countAvailableBySize(SpotSize size) {
        return spotStorage.values().stream()
                .filter(spot -> spot.getSpotSize() == size)
                .filter(ParkingSpot::isAvailable)
                .count();
    }

    /**
     * Returns all spots filtered by a given status (AVAILABLE or OCCUPIED).
     *
     * @param status the status to filter by
     * @return list of spots with that status
     */
    public List<ParkingSpot> findByStatus(SpotStatus status) {
        return spotStorage.values().stream()
                .filter(spot -> spot.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Returns the total number of spots stored.
     */
    public int totalCount() {
        return spotStorage.size();
    }
}
