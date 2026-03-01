package com.smartparking.service;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.TransactionStatus;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.InvalidVehicleException;
import com.smartparking.exception.TicketNotFoundException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.Vehicle;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The main orchestrator of the parking system.
 *
 * This service coordinates between all other services and repositories:
 * - Uses SpotAllocationService to find and assign spots
 * - Uses FeeCalculationService to compute charges
 * - Reads/writes from ParkingSpotRepository & ParkingTicketRepository
 *
 * SOLID – SRP: Handles only high-level parking operations (check-in, check-out,
 * availability).
 *
 * SOLID – DIP (Dependency Inversion Principle):
 * This class depends on ABSTRACTIONS (the service/repo objects passed in),
 * not on concrete implementations hardcoded inside the class.
 * This makes it easy to swap implementations (e.g., a real DB) later.
 */
public class ParkingService {

    // All dependencies are injected via the constructor
    private final ParkingSpotRepository spotRepository;
    private final ParkingTicketRepository ticketRepository;
    private final SpotAllocationService allocationService;
    private final FeeCalculationService feeService;

    public ParkingService(ParkingSpotRepository spotRepository,
            ParkingTicketRepository ticketRepository,
            SpotAllocationService allocationService,
            FeeCalculationService feeService) {
        this.spotRepository = spotRepository;
        this.ticketRepository = ticketRepository;
        this.allocationService = allocationService;
        this.feeService = feeService;
    }

    // -------------------------------------------------------------------------
    // CHECK-IN: A vehicle enters the parking lot
    // -------------------------------------------------------------------------

    /**
     * Parks a vehicle and returns its parking ticket.
     *
     * Steps:
     * 1. Validate the license plate (must not be empty)
     * 2. Make sure this vehicle isn't already parked
     * 3. Create a Vehicle object
     * 4. Ask SpotAllocationService to find and reserve a spot
     * 5. Create a ParkingTicket with the entry time
     * 6. Save the ticket and return it to the caller (for display)
     *
     * @param licensePlate the vehicle's license plate
     * @param vehicleType  MOTORCYCLE, CAR, or BUS
     * @return the newly created ParkingTicket
     * @throws InvalidVehicleException  if the plate is blank
     * @throws NoSpotAvailableException if no spot is free for this vehicle type
     */
    public ParkingTicket checkIn(String licensePlate, VehicleType vehicleType) {

        // Step 1: Validate input
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new InvalidVehicleException("License plate cannot be empty.");
        }

        String cleanedPlate = licensePlate.trim().toUpperCase();

        // Step 2: Check if this vehicle is already inside
        if (ticketRepository.findActiveByLicensePlate(cleanedPlate).isPresent()) {
            throw new InvalidVehicleException(
                    "Vehicle with plate " + cleanedPlate + " is already parked.");
        }

        // Step 3: Build the Vehicle object
        String vehicleId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Vehicle vehicle = new Vehicle(vehicleId, cleanedPlate, vehicleType);

        // Step 4: Allocate the best available spot (may throw NoSpotAvailableException)
        ParkingSpot assignedSpot = allocationService.allocateSpot(vehicleType);

        // Step 5: Create the ticket
        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDateTime now = LocalDateTime.now();
        ParkingTicket ticket = new ParkingTicket(ticketId, vehicle, assignedSpot, now);

        // Step 6: Persist the ticket
        ticketRepository.save(ticket);

        return ticket;
    }

    // -------------------------------------------------------------------------
    // CHECK-OUT: A vehicle leaves the parking lot
    // -------------------------------------------------------------------------

    /**
     * Processes a vehicle's exit and calculates the fee.
     *
     * Steps:
     * 1. Find the ticket by ID (throw if not found)
     * 2. Make sure it's still ACTIVE (can't check out an already-exited ticket)
     * 3. Record the exit time
     * 4. Calculate the fee using FeeCalculationService
     * 5. Update ticket status to COMPLETED
     * 6. Free the parking spot
     * 7. Save everything and return the completed ticket
     *
     * @param ticketId the ticket ID given to the driver at check-in
     * @return the completed ParkingTicket with fee and exit time filled in
     * @throws TicketNotFoundException if the ticket ID doesn't exist
     */
    public ParkingTicket checkOut(String ticketId) {

        // Step 1: Find the ticket
        ParkingTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(
                        "Ticket not found: " + ticketId));

        // Step 2: Ensure it's still active
        if (ticket.getStatus() == TransactionStatus.COMPLETED) {
            throw new InvalidVehicleException(
                    "This ticket has already been checked out.");
        }

        // Step 3: Record exit time
        LocalDateTime exitTime = LocalDateTime.now();
        ticket.setExitTime(exitTime);

        // Step 4: Calculate fee
        double fee = feeService.calculateFee(
                ticket.getVehicle().getVehicleType(),
                ticket.getEntryTime(),
                exitTime);
        ticket.setFee(fee);

        // Step 5: Mark ticket as completed
        ticket.setStatus(TransactionStatus.COMPLETED);

        // Step 6: Free the spot (so next vehicle can use it)
        allocationService.releaseSpot(ticket.getParkingSpot());

        // Step 7: Update the ticket in storage
        ticketRepository.save(ticket);

        return ticket;
    }

    // -------------------------------------------------------------------------
    // AVAILABILITY: Real-time spot availability
    // -------------------------------------------------------------------------

    /**
     * Returns a summary of available spots grouped by SpotSize.
     *
     * The map looks like:
     * { SMALL=8, MEDIUM=5, LARGE=2 }
     *
     * @return map from SpotSize → count of available spots
     */
    public Map<SpotSize, Long> getAvailability() {
        Map<SpotSize, Long> availability = new HashMap<>();
        for (SpotSize size : SpotSize.values()) {
            long count = spotRepository.countAvailableBySize(size);
            availability.put(size, count);
        }
        return availability;
    }

    /**
     * Retrieves a ticket by ID (for display purposes).
     *
     * @param ticketId the ticket ID
     * @return the ParkingTicket
     * @throws TicketNotFoundException if not found
     */
    public ParkingTicket getTicket(String ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(
                        "Ticket not found: " + ticketId));
    }

    /**
     * Returns all tickets (active + completed).
     * Useful for admin reporting.
     *
     * @return list of all ParkingTickets
     */
    public List<ParkingTicket> getAllTickets() {
        return ticketRepository.findAll();
    }

    /**
     * Returns all parking spots (for admin/debugging views).
     *
     * @return list of all ParkingSpots
     */
    public List<ParkingSpot> getAllSpots() {
        return spotRepository.findAll();
    }
}
