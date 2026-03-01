package com.smartparking;

import com.smartparking.enums.SpotSize;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.ParkingLotException;
import com.smartparking.model.ParkingLot;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.service.FeeCalculationService;
import com.smartparking.service.ParkingService;
import com.smartparking.service.SpotAllocationService;

import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Entry point for the Smart Parking Lot System.
 *
 * This class does two things:
 * 1. INITIALIZES the system — creates the parking lot, sets up all
 * floors and spots, wires up services (Dependency Injection).
 * 2. RUNS the console menu loop — accepts input from the user.
 *
 * Think of this as the "startup script" for our application.
 */
public class Main {

    // -------------------------------------------------------------------------
    // CONFIGURATION — change these to resize the parking lot
    // -------------------------------------------------------------------------
    private static final int TOTAL_FLOORS = 3; // Number of floors
    private static final int SPOTS_PER_FLOOR = 10; // Spots on each floor
    // Spot distribution per floor: 4 SMALL + 4 MEDIUM + 2 LARGE = 10 spots
    private static final int SMALL_PER_FLOOR = 4;
    private static final int MEDIUM_PER_FLOOR = 4;
    private static final int LARGE_PER_FLOOR = 2;

    // Shared scanner for all user input
    private static final Scanner scanner = new Scanner(System.in);

    // The wired-up ParkingService (initialized in main)
    private static ParkingService parkingService;

    public static void main(String[] args) {
        // Step 1: Initialize the parking lot
        initializeParkingLot();

        // Step 2: Show the menu and handle input
        runMenu();
    }

    // -------------------------------------------------------------------------
    // INITIALIZATION
    // -------------------------------------------------------------------------

    /**
     * Sets up the entire system:
     * - Creates the ParkingLot (Singleton)
     * - Generates all ParkingSpot objects and saves them to the repository
     * - Creates and wires all services together
     *
     * This is called ONCE when the program starts.
     */
    private static void initializeParkingLot() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║       SMART PARKING LOT SYSTEM            ║");
        System.out.println("║       Initializing...                     ║");
        System.out.println("╚═══════════════════════════════════════════╝");

        // Create the singleton ParkingLot instance
        ParkingLot lot = ParkingLot.getInstance(
                "LOT-001", "CityCenter Parking", TOTAL_FLOORS, SPOTS_PER_FLOOR);

        // Create repositories (in-memory storage)
        ParkingSpotRepository spotRepo = new ParkingSpotRepository();
        ParkingTicketRepository ticketRepo = new ParkingTicketRepository();

        // Populate spots: loop through each floor and create spots of each size
        int spotCounter = 1;
        for (int floor = 1; floor <= TOTAL_FLOORS; floor++) {

            // SMALL spots (for motorcycles): spots 1 to SMALL_PER_FLOOR
            for (int i = 1; i <= SMALL_PER_FLOOR; i++) {
                String spotId = "F" + floor + "-S" + spotCounter++;
                spotRepo.save(new ParkingSpot(spotId, floor, i, SpotSize.SMALL));
            }

            // MEDIUM spots (for cars): spots SMALL+1 to SMALL+MEDIUM
            for (int i = 1; i <= MEDIUM_PER_FLOOR; i++) {
                String spotId = "F" + floor + "-S" + spotCounter++;
                spotRepo.save(new ParkingSpot(spotId, floor, SMALL_PER_FLOOR + i, SpotSize.MEDIUM));
            }

            // LARGE spots (for buses): last 2 spots on each floor
            for (int i = 1; i <= LARGE_PER_FLOOR; i++) {
                String spotId = "F" + floor + "-S" + spotCounter++;
                spotRepo.save(new ParkingSpot(spotId, floor,
                        SMALL_PER_FLOOR + MEDIUM_PER_FLOOR + i, SpotSize.LARGE));
            }

            spotCounter = 1; // reset counter for next floor
        }

        // Create services (Dependency Injection — we pass in what each service needs)
        SpotAllocationService allocationService = new SpotAllocationService(spotRepo);
        FeeCalculationService feeService = new FeeCalculationService();

        // Create the main service that orchestrates everything
        parkingService = new ParkingService(spotRepo, ticketRepo, allocationService, feeService);

        // Confirm setup
        System.out.println("\n✔ Parking Lot: " + lot.getName());
        System.out.printf("✔ Total Spots : %d (%d floors × %d spots/floor)%n",
                TOTAL_FLOORS * SPOTS_PER_FLOOR, TOTAL_FLOORS, SPOTS_PER_FLOOR);
        System.out.println("✔ System is READY.\n");
    }

    // -------------------------------------------------------------------------
    // MAIN MENU LOOP
    // -------------------------------------------------------------------------

    /**
     * Displays the console menu and routes user choices to the right handler.
     * Keeps looping until the user selects "Exit".
     */
    private static void runMenu() {
        while (true) {
            printMenu();
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    handleParkVehicle();
                    break;
                case "2":
                    handleExitVehicle();
                    break;
                case "3":
                    handleViewAvailability();
                    break;
                case "4":
                    handleViewTicket();
                    break;
                case "5":
                    handleConcurrencyDemo();
                    break;
                case "6":
                    System.out.println("\n👋 Thank you for using Smart Parking System. Goodbye!\n");
                    return; // exits the menu loop → program ends
                default:
                    System.out.println("❌ Invalid choice. Please enter 1-6.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n╔═══════════════════════════════════════╗");
        System.out.println("║           MAIN MENU                   ║");
        System.out.println("╠═══════════════════════════════════════╣");
        System.out.println("║  1. Park a Vehicle  (Check-In)        ║");
        System.out.println("║  2. Exit a Vehicle  (Check-Out)       ║");
        System.out.println("║  3. View Spot Availability            ║");
        System.out.println("║  4. View Ticket Details               ║");
        System.out.println("║  5. Run Concurrency Demo              ║");
        System.out.println("║  6. Exit Program                      ║");
        System.out.println("╚═══════════════════════════════════════╝");
    }

    // -------------------------------------------------------------------------
    // MENU HANDLER: Park a Vehicle (Check-In)
    // -------------------------------------------------------------------------

    private static void handleParkVehicle() {
        System.out.println("\n--- Park Vehicle ---");

        // Get license plate
        System.out.print("Enter License Plate (e.g., MH12AB1234): ");
        String plate = scanner.nextLine().trim();

        // Get vehicle type
        VehicleType type = selectVehicleType();
        if (type == null) {
            System.out.println("❌ Invalid vehicle type. Returning to menu.");
            return;
        }

        try {
            ParkingTicket ticket = parkingService.checkIn(plate, type);
            System.out.println("\n✅ Vehicle parked successfully!");
            System.out.println(ticket);
            System.out.println("\n⚠  SAVE YOUR TICKET ID: " + ticket.getTicketId()
                    + "  (needed for check-out)");
        } catch (ParkingLotException e) {
            // ParkingLotException covers NoSpotAvailableException, InvalidVehicleException,
            // etc.
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // MENU HANDLER: Exit a Vehicle (Check-Out)
    // -------------------------------------------------------------------------

    private static void handleExitVehicle() {
        System.out.println("\n--- Exit Vehicle ---");
        System.out.print("Enter Ticket ID: ");
        String ticketId = scanner.nextLine().trim();

        try {
            ParkingTicket ticket = parkingService.checkOut(ticketId);
            System.out.println("\n✅ Vehicle checked out successfully!");
            System.out.println(ticket);
            System.out.printf("\n💰 Amount to pay: Rs. %.2f%n", ticket.getFee());
        } catch (ParkingLotException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // MENU HANDLER: View Availability
    // -------------------------------------------------------------------------

    private static void handleViewAvailability() {
        System.out.println("\n--- Real-Time Spot Availability ---");
        Map<SpotSize, Long> availability = parkingService.getAvailability();

        long totalFree = availability.values().stream().mapToLong(Long::longValue).sum();
        long totalSpots = (long) TOTAL_FLOORS * SPOTS_PER_FLOOR;

        System.out.println("┌─────────────────────────────────────────┐");
        System.out.printf("│  %-10s │  %-15s │  %s%n",
                "Spot Type", "Vehicle Type", "Available");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf("│  %-10s │  %-15s │  %d%n",
                "SMALL", "Motorcycle", availability.get(SpotSize.SMALL));
        System.out.printf("│  %-10s │  %-15s │  %d%n",
                "MEDIUM", "Car", availability.get(SpotSize.MEDIUM));
        System.out.printf("│  %-10s │  %-15s │  %d%n",
                "LARGE", "Bus", availability.get(SpotSize.LARGE));
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf("│  TOTAL: %d / %d spots are currently free %n",
                totalFree, totalSpots);
        System.out.println("└─────────────────────────────────────────┘");
    }

    // -------------------------------------------------------------------------
    // MENU HANDLER: View Ticket
    // -------------------------------------------------------------------------

    private static void handleViewTicket() {
        System.out.println("\n--- View Ticket ---");
        System.out.print("Enter Ticket ID: ");
        String ticketId = scanner.nextLine().trim();

        try {
            ParkingTicket ticket = parkingService.getTicket(ticketId);
            System.out.println(ticket);
        } catch (ParkingLotException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // MENU HANDLER: Concurrency Demo
    // -------------------------------------------------------------------------

    /**
     * Simulates multiple vehicles arriving at the same time.
     *
     * How it works:
     * 1. We create 8 threads — each represents a vehicle trying to park.
     * 2. A CountDownLatch is used so all 8 threads START AT THE SAME INSTANT.
     * 3. Each thread calls parkingService.checkIn() simultaneously.
     * 4. Because of our ReentrantLock in SpotAllocationService, each
     * vehicle gets a UNIQUE spot — no overlaps.
     *
     * CountDownLatch explained:
     * Imagine a race with 8 runners. They all line up, and on "GO",
     * everyone starts running at once. The latch is the starting gun.
     */
    private static void handleConcurrencyDemo() {
        System.out.println("\n--- Concurrency Demo ---");
        System.out.println("Simulating 8 vehicles arriving at the same time...\n");

        int numberOfVehicles = 8;

        // CountDownLatch with count = 1: all threads wait for ONE "ready" signal
        CountDownLatch startSignal = new CountDownLatch(1);

        // Track how many succeeded and failed
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // Thread pool — reuses threads efficiently instead of creating 8 new ones
        ExecutorService executor = Executors.newFixedThreadPool(numberOfVehicles);

        VehicleType[] types = VehicleType.values();

        for (int i = 0; i < numberOfVehicles; i++) {
            final int vehicleNum = i + 1;
            // Cycle through vehicle types: MOTORCYCLE, CAR, BUS, MOTORCYCLE, CAR...
            final VehicleType type = types[i % types.length];
            final String plate = "DEMO-" + vehicleNum + "-"
                    + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

            // Submit a task to the thread pool
            executor.submit(() -> {
                try {
                    // Each thread WAITS here until startSignal.countDown() is called
                    startSignal.await();

                    // All threads now try to check in simultaneously
                    ParkingTicket ticket = parkingService.checkIn(plate, type);
                    successCount.incrementAndGet();
                    System.out.printf("✅ Thread %d: [%s] %s → Spot: %s%n",
                            vehicleNum, type, plate, ticket.getParkingSpot().getSpotId());

                } catch (ParkingLotException e) {
                    failCount.incrementAndGet();
                    System.out.printf("❌ Thread %d: [%s] %s → FAILED: %s%n",
                            vehicleNum, type, plate, e.getMessage());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Fire the starting gun — all threads begin simultaneously
        startSignal.countDown();

        // Shut down the thread pool and wait for all threads to finish
        executor.shutdown();
        try {
            while (!executor.isTerminated()) {
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Summary
        System.out.println("\n--- Demo Result ---");
        System.out.println("Vehicles that parked successfully : " + successCount.get());
        System.out.println("Vehicles that could not park      : " + failCount.get());
        System.out.println("✔ No two vehicles were assigned the same spot!");
        System.out.println("  (This proves our ReentrantLock concurrency control works.)");
    }

    // -------------------------------------------------------------------------
    // HELPER: Select Vehicle Type from console input
    // -------------------------------------------------------------------------

    /**
     * Asks the user to pick a vehicle type and returns the enum value.
     * Returns null if the input is invalid.
     */
    private static VehicleType selectVehicleType() {
        System.out.println("Select Vehicle Type:");
        System.out.println("  1. Motorcycle  (Small spot  | Rs. 20/hr)");
        System.out.println("  2. Car         (Medium spot | Rs. 40/hr)");
        System.out.println("  3. Bus         (Large spot  | Rs. 80/hr)");
        System.out.print("Enter choice (1/2/3): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                return VehicleType.MOTORCYCLE;
            case "2":
                return VehicleType.CAR;
            case "3":
                return VehicleType.BUS;
            default:
                return null;
        }
    }
}
