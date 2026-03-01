package com.smartparking.model;

import com.smartparking.enums.TransactionStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a parking ticket — the record of a single parking session.
 *
 * When a vehicle checks IN → a ticket is created (status = ACTIVE)
 * When the vehicle checks OUT → the ticket is updated (status = COMPLETED, fee
 * set)
 *
 * SOLID – SRP: This class only holds session data. Fee calculation
 * is handled separately by FeeCalculationService.
 */
public class ParkingTicket {

    // A unique ticket ID shown to the driver (like a receipt number)
    private final String ticketId;

    // The vehicle that owns this ticket
    private final Vehicle vehicle;

    // The spot assigned to this vehicle
    private final ParkingSpot parkingSpot;

    // When the vehicle entered the parking lot
    private final LocalDateTime entryTime;

    // When the vehicle left (null until checkout happens)
    private LocalDateTime exitTime;

    // The amount the driver must pay (₹) — set during checkout
    private double fee;

    // ACTIVE while parked, COMPLETED after checkout
    private TransactionStatus status;

    // Formatter for displaying date/time nicely
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Constructor — called at check-in
    public ParkingTicket(String ticketId, Vehicle vehicle,
            ParkingSpot parkingSpot, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.parkingSpot = parkingSpot;
        this.entryTime = entryTime;
        this.exitTime = null; // not set yet
        this.fee = 0.0; // not calculated yet
        this.status = TransactionStatus.ACTIVE;
    }

    // --- Getters ---

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getParkingSpot() {
        return parkingSpot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getFee() {
        return fee;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    // --- Setters (only for fields that change during checkout) ---

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    // Shows a nicely formatted ticket summary
    @Override
    public String toString() {
        String exit = (exitTime != null) ? exitTime.format(FORMATTER) : "Still Parked";
        return String.format(
                "\n========== PARKING TICKET ==========\n" +
                        "  Ticket ID   : %s\n" +
                        "  License     : %s\n" +
                        "  Vehicle Type: %s\n" +
                        "  Spot        : %s (Floor %d)\n" +
                        "  Entry Time  : %s\n" +
                        "  Exit Time   : %s\n" +
                        "  Fee         : Rs. %.2f\n" +
                        "  Status      : %s\n" +
                        "=====================================",
                ticketId,
                vehicle.getLicensePlate(),
                vehicle.getVehicleType(),
                parkingSpot.getSpotId(),
                parkingSpot.getFloor(),
                entryTime.format(FORMATTER),
                exit,
                fee,
                status);
    }
}
