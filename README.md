# Smart Parking Lot System 🚗🏍️🚌

A **Low-Level Design (LLD)** project implementing a multi-floor Smart Parking Lot in **Core Java** — no frameworks, no databases.

---

## Features

| Feature | Description |
|---------|-------------|
| 🅿️ **Spot Allocation** | Auto-assigns the nearest available spot based on vehicle type |
| 🎫 **Check-In / Check-Out** | Issues tickets on entry, calculates fees on exit |
| 💰 **Fee Calculation** | Tiered rates by vehicle type with 15-min billing increments |
| 📊 **Real-Time Availability** | Live count of free spots per size |
| 🔒 **Concurrency Safe** | `ReentrantLock` + `ConcurrentHashMap` prevent race conditions |
| 🧵 **Concurrency Demo** | Built-in 8-thread simultaneous parking simulation |

---

## Parking Fees

| Vehicle Type | Spot Size | Rate/Hour | Minimum |
|--------------|-----------|-----------|---------|
| Motorcycle   | SMALL     | ₹ 20      | ₹ 20    |
| Car          | MEDIUM    | ₹ 40      | ₹ 40    |
| Bus          | LARGE     | ₹ 80      | ₹ 80    |

---

## Project Structure

```
Smart Parking Lot System/
├── src/
│   └── com/smartparking/
│       ├── enums/
│       │   ├── VehicleType.java
│       │   ├── SpotSize.java
│       │   ├── SpotStatus.java
│       │   └── TransactionStatus.java
│       ├── exception/
│       │   ├── ParkingLotException.java        ← Base exception
│       │   ├── NoSpotAvailableException.java
│       │   ├── InvalidVehicleException.java
│       │   └── TicketNotFoundException.java
│       ├── model/
│       │   ├── Vehicle.java
│       │   ├── ParkingSpot.java                ← Thread-safe (synchronized)
│       │   ├── ParkingTicket.java
│       │   └── ParkingLot.java                 ← Singleton pattern
│       ├── repository/
│       │   ├── ParkingSpotRepository.java      ← ConcurrentHashMap
│       │   └── ParkingTicketRepository.java    ← ConcurrentHashMap
│       ├── service/
│       │   ├── SpotAllocationService.java      ← ReentrantLock
│       │   ├── FeeCalculationService.java      ← Pure logic
│       │   └── ParkingService.java             ← Orchestrator (DIP)
│       └── Main.java                           ← Console UI + Concurrency Demo
├── docs/
│   ├── Design_Notes.md         ← UML diagram & design decisions
│   └── Setup_Instructions.md  ← How to compile and run
└── README.md
```

---

## SOLID Principles

| Principle | Applied |
|-----------|---------|
| **S**RP | Each class has exactly one responsibility |
| **O**CP | New vehicle types need only 2-line changes |
| **L**SP | All custom exceptions are interchangeable |
| **I**SP | Small, focused service interfaces |
| **D**IP | `ParkingService` depends on injected abstractions, not concrete instances |

---

## Design Patterns

- **Singleton** — `ParkingLot` (one lot per application lifecycle)
- **Repository Pattern** — Separates data access from business logic
- **Service Layer** — Organizes business logic into focused services
- **Dependency Injection** — Services receive dependencies via constructors

---

## How to Run

See **[docs/Setup_Instructions.md](docs/Setup_Instructions.md)** for full instructions.

**Quick start:**
```bash
# From project root:
mkdir out
javac -d out src\com\smartparking\enums\*.java src\com\smartparking\exception\*.java src\com\smartparking\model\*.java src\com\smartparking\repository\*.java src\com\smartparking\service\*.java src\com\smartparking\Main.java
java -cp out com.smartparking.Main
```

---

## Concurrency Safety

The system handles multiple vehicles arriving simultaneously:

1. **`ConcurrentHashMap`** — Thread-safe in-memory storage (spots + tickets)
2. **`synchronized` methods** — `ParkingSpot.occupy()` / `free()` are atomic
3. **`ReentrantLock`** — The full "find-a-spot + mark-occupied" operation is locked in `SpotAllocationService`, preventing two threads from allocating the same spot
4. **`volatile` keyword** — Spot status is always fresh across threads

---

*Built as part of the Smart Parking Lot LLD assignment — February 2026*
