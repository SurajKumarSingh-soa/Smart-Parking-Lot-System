package com.smartparking.service;

import com.smartparking.enums.VehicleType;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Calculates the parking fee for a vehicle based on:
 * 1. How long it was parked (duration)
 * 2. The type of vehicle (motorcycle is cheaper than bus)
 *
 * Fee Schedule (per hour):
 * MOTORCYCLE → Rs. 20 / hour
 * CAR → Rs. 40 / hour
 * BUS → Rs. 80 / hour
 *
 * Billing Rules:
 * - Minimum charge = 1 hour (even if parked for 20 minutes)
 * - After the 1st hour, billing is in 15-minute increments
 * (i.e., you pay for every started 15-minute block)
 *
 * SOLID – SRP: This class ONLY calculates fees.
 * It doesn't know about spots, tickets, or repositories.
 *
 * SOLID – OCP: New rates can be added (e.g., TRUCK type) by extending
 * `getRatePerHour()` without touching any other class.
 */
public class FeeCalculationService {

    // Rates (in Rupees) per hour for each vehicle type
    private static final double RATE_MOTORCYCLE = 20.0;
    private static final double RATE_CAR = 40.0;
    private static final double RATE_BUS = 80.0;

    // Minimum billable time = 1 hour (60 minutes)
    private static final int MINIMUM_MINUTES = 60;

    // After 1st hour, bill in 15-minute increments
    private static final int INCREMENT_MINUTES = 15;

    /**
     * Returns the hourly rate for a given vehicle type.
     *
     * @param vehicleType the vehicle type
     * @return rate in Rs. per hour
     */
    public double getRatePerHour(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return RATE_MOTORCYCLE;
            case CAR:
                return RATE_CAR;
            case BUS:
                return RATE_BUS;
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        }
    }

    /**
     * Calculates the total fee for a parking session.
     *
     * How it works:
     * 1. Calculate actual duration in minutes.
     * 2. Apply minimum (60 min) if parked less than an hour.
     * 3. Round UP to the nearest 15-minute block.
     * 4. Convert minutes → hours and multiply by hourly rate.
     *
     * Example:
     * A CAR parked for 75 minutes:
     * → Exceeds 60-min minimum ✓
     * → 75 minutes → round up to nearest 15 = 75 (already multiple of 15)
     * → 75 / 60 = 1.25 hours × Rs. 40 = Rs. 50.00
     *
     * @param vehicleType the type of vehicle
     * @param entryTime   when the vehicle entered
     * @param exitTime    when the vehicle left
     * @return the calculated fee in Rupees
     */
    public double calculateFee(VehicleType vehicleType,
            LocalDateTime entryTime,
            LocalDateTime exitTime) {

        // Step 1: Get actual duration in minutes
        long actualMinutes = ChronoUnit.MINUTES.between(entryTime, exitTime);

        // Step 2: Apply minimum billing period
        long billableMinutes = Math.max(actualMinutes, MINIMUM_MINUTES);

        // Step 3: Round UP to nearest 15-minute block
        // Formula: ceil(x / 15) * 15
        // Example: 70 → ceil(70/15) = ceil(4.67) = 5 → 5 * 15 = 75 minutes
        long roundedMinutes = (long) Math.ceil((double) billableMinutes / INCREMENT_MINUTES)
                * INCREMENT_MINUTES;

        // Step 4: Convert to hours and multiply by rate
        double hours = roundedMinutes / 60.0;
        double rate = getRatePerHour(vehicleType);

        return Math.round(hours * rate * 100.0) / 100.0; // round to 2 decimal places
    }
}
