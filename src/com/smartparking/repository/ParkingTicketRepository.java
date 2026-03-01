package com.smartparking.repository;

import com.smartparking.enums.TransactionStatus;
import com.smartparking.model.ParkingTicket;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for ParkingTicket — stores and retrieves ticket data.
 *
 * Again uses ConcurrentHashMap for thread-safe access.
 *
 * SOLID – SRP: This class ONLY manages ticket persistence (storage/retrieval).
 * The ticket creation and fee calculation happen in services.
 */
public class ParkingTicketRepository {

    // In-memory storage: ticketId → ParkingTicket
    private final ConcurrentHashMap<String, ParkingTicket> ticketStorage = new ConcurrentHashMap<>();

    /**
     * Saves a new ticket or updates an existing one.
     *
     * @param ticket the ParkingTicket to save
     */
    public void save(ParkingTicket ticket) {
        ticketStorage.put(ticket.getTicketId(), ticket);
    }

    /**
     * Looks up a ticket by its ID.
     *
     * @param ticketId the ticket ID (given to driver at check-in)
     * @return Optional with the ticket, or empty if not found
     */
    public Optional<ParkingTicket> findById(String ticketId) {
        return Optional.ofNullable(ticketStorage.get(ticketId));
    }

    /**
     * Returns ALL tickets ever created (active and completed).
     *
     * @return list of all tickets
     */
    public List<ParkingTicket> findAll() {
        return new ArrayList<>(ticketStorage.values());
    }

    /**
     * Finds the ACTIVE ticket for a specific license plate.
     *
     * Useful to check if a vehicle is already parked
     * (prevents double-parking with the same plate).
     *
     * @param licensePlate the vehicle's license plate
     * @return Optional with the active ticket, or empty if vehicle isn't parked
     */
    public Optional<ParkingTicket> findActiveByLicensePlate(String licensePlate) {
        return ticketStorage.values().stream()
                .filter(t -> t.getVehicle().getLicensePlate()
                        .equalsIgnoreCase(licensePlate)) // match plate
                .filter(t -> t.getStatus() == TransactionStatus.ACTIVE) // still parked
                .findFirst();
    }

    /**
     * Returns all completed (historical) tickets.
     *
     * @return list of completed parking sessions
     */
    public List<ParkingTicket> findCompleted() {
        return ticketStorage.values().stream()
                .filter(t -> t.getStatus() == TransactionStatus.COMPLETED)
                .collect(Collectors.toList());
    }
}
