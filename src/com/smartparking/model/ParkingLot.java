package com.smartparking.model;

/**
 * Represents the parking lot itself — its name, number of floors,
 * and how many spots are on each floor.
 *
 * Design Pattern — Singleton:
 * There is only ONE parking lot in our system, so we use the
 * Singleton pattern to ensure only one instance is ever created.
 *
 * How Singleton works:
 * 1. The constructor is private → no one can do `new ParkingLot()`
 * 2. A static instance is stored inside the class
 * 3. `getInstance()` returns that same instance every time
 *
 * SOLID – SRP: This class only holds the lot's configuration data.
 */
public class ParkingLot {

    // 1. The single instance — 'volatile' for thread-safety
    private static volatile ParkingLot instance;

    private final String lotId;
    private final String name;
    private final int totalFloors; // How many floors the lot has
    private final int spotsPerFloor; // How many spots on each floor

    // 2. Private constructor — only this class can call it
    private ParkingLot(String lotId, String name, int totalFloors, int spotsPerFloor) {
        this.lotId = lotId;
        this.name = name;
        this.totalFloors = totalFloors;
        this.spotsPerFloor = spotsPerFloor;
    }

    /**
     * 3. Static factory method — returns the single instance.
     * Uses "double-checked locking" for thread-safe lazy initialization.
     *
     * "Lazy initialization" means we only create the object the
     * first time it's needed, not when the program starts.
     */
    public static ParkingLot getInstance(String lotId, String name,
            int totalFloors, int spotsPerFloor) {
        if (instance == null) { // First check (without lock)
            synchronized (ParkingLot.class) { // Lock so only one thread enters
                if (instance == null) { // Second check (with lock)
                    instance = new ParkingLot(lotId, name, totalFloors, spotsPerFloor);
                }
            }
        }
        return instance;
    }

    /**
     * Returns the existing instance (must have been created already).
     * Used everywhere in the app after initial setup.
     */
    public static ParkingLot getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "ParkingLot not initialized. Call getInstance(id, name, floors, spots) first.");
        }
        return instance;
    }

    // --- Getters ---

    public String getLotId() {
        return lotId;
    }

    public String getName() {
        return name;
    }

    public int getTotalFloors() {
        return totalFloors;
    }

    public int getSpotsPerFloor() {
        return spotsPerFloor;
    }

    @Override
    public String toString() {
        return String.format("ParkingLot[id=%s, name=%s, floors=%d, spotsPerFloor=%d]",
                lotId, name, totalFloors, spotsPerFloor);
    }
}
