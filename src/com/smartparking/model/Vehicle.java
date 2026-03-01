package com.smartparking.model;

import com.smartparking.enums.VehicleType;

/**
 * Represents a vehicle that enters the parking lot.
 *
 * SOLID – Single Responsibility Principle (SRP):
 * This class ONLY holds vehicle data. It does not park itself
 * or calculate fees — those are handled by separate services.
 */
public class Vehicle {

    // A unique ID for this vehicle object (generated automatically)
    private final String vehicleId;

    // The license plate (e.g., "MH12AB1234") — used to identify the vehicle
    private final String licensePlate;

    // The type of vehicle: MOTORCYCLE, CAR, or BUS
    private final VehicleType vehicleType;

    // Constructor: called when a new vehicle checks in
    public Vehicle(String vehicleId, String licensePlate, VehicleType vehicleType) {
        this.vehicleId = vehicleId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
    }

    // --- Getters (no setters — vehicle data should not change after creation) ---

    public String getVehicleId() {
        return vehicleId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    // Nicely formatted string showing vehicle details
    @Override
    public String toString() {
        return String.format("Vehicle[id=%s, plate=%s, type=%s]",
                vehicleId, licensePlate, vehicleType);
    }
}
