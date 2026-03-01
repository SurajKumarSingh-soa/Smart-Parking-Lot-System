# Smart Parking Lot System — Design Notes

## Overview

This document describes the design decisions, data model, and UML diagram for the Smart Parking Lot System implemented in Core Java.

---

## UML Class Diagram (ASCII)

```
+------------------+          +-------------------+
|    ParkingLot    |          |      Vehicle       |
|  (Singleton)     |          +-------------------+
+------------------+          | - vehicleId: String|
| - lotId: String  |          | - licensePlate    |
| - name: String   |          | - vehicleType     |
| - totalFloors    |          |   : VehicleType   |
| - spotsPerFloor  |          +-------------------+
+------------------+          | + getters()         |
| + getInstance()  |          +-------------------+
+------------------+                   |
                                        | uses
          +-----------------------------+
          |
          v
+-------------------+        1        +--------------------+
|   ParkingTicket   |◄────────────────|   ParkingSpot      |
+-------------------+                 +--------------------+
| - ticketId        |                 | - spotId: String   |
| - vehicle         |                 | - floor: int       |
| - parkingSpot     |                 | - spotNumber: int  |
| - entryTime       |                 | - spotSize: SpotSize|
| - exitTime        |                 | - status: SpotStatus|
| - fee: double     |                 +--------------------+
| - status          |                 | + occupy()  (sync) |
|   : TransactionStatus|              | + free()    (sync) |
+-------------------+                 | + isAvailable()    |
| + setters/getters |                 +--------------------+
+-------------------+

Enums:
  VehicleType { MOTORCYCLE, CAR, BUS }
  SpotSize    { SMALL, MEDIUM, LARGE }
  SpotStatus  { AVAILABLE, OCCUPIED }
  TransactionStatus { ACTIVE, COMPLETED }

Exceptions (all extend ParkingLotException):
  - NoSpotAvailableException
  - InvalidVehicleException
  - TicketNotFoundException


Repositories (In-Memory ConcurrentHashMap):
+---------------------------+    +----------------------------+
| ParkingSpotRepository     |    | ParkingTicketRepository    |
+---------------------------+    +----------------------------+
| + save(spot)              |    | + save(ticket)             |
| + findById(id)            |    | + findById(id)             |
| + findAvailableBySize(sz) |    | + findActiveByPlate(plate) |
| + countAvailableBySize(sz)|    | + findAll()                |
| + findByStatus(status)    |    | + findCompleted()          |
+---------------------------+    +----------------------------+


Services:
+----------------------------+
| SpotAllocationService      |   ← uses ReentrantLock
+----------------------------+
| + getRequiredSpotSize(type)|
| + allocateSpot(type)       |
| + releaseSpot(spot)        |
+----------------------------+
           |
+----------------------------+
| FeeCalculationService      |   ← Pure calculation, no state
+----------------------------+
| + getRatePerHour(type)     |
| + calculateFee(type,in,out)|
+----------------------------+
           |
+----------------------------+
| ParkingService             |   ← Orchestrator (DIP)
+----------------------------+
| + checkIn(plate, type)     |
| + checkOut(ticketId)       |
| + getAvailability()        |
| + getTicket(ticketId)      |
| + getAllTickets()           |
+----------------------------+
```

---

## Data Model

### Vehicle
| Field        | Type        | Description                     |
|--------------|-------------|----------------------------------|
| vehicleId    | String (UUID) | Unique internal ID              |
| licensePlate | String      | e.g., "MH12AB1234" (uppercased) |
| vehicleType  | VehicleType | MOTORCYCLE / CAR / BUS          |

### ParkingSpot
| Field       | Type      | Description                          |
|-------------|-----------|---------------------------------------|
| spotId      | String    | e.g., "F1-S3" (Floor 1, Spot 3)      |
| floor       | int       | Floor number (1, 2, 3…)               |
| spotNumber  | int       | Spot number on that floor             |
| spotSize    | SpotSize  | SMALL / MEDIUM / LARGE                |
| status      | SpotStatus| AVAILABLE / OCCUPIED (volatile+sync)  |

### ParkingTicket (Transaction Record)
| Field       | Type              | Description                        |
|-------------|-------------------|------------------------------------|
| ticketId    | String            | e.g., "TKT-A1B2C3D4"             |
| vehicle     | Vehicle           | The vehicle object                 |
| parkingSpot | ParkingSpot       | The assigned spot                  |
| entryTime   | LocalDateTime     | When the vehicle entered           |
| exitTime    | LocalDateTime     | When it left (null if still parked)|
| fee         | double            | Amount due in ₹                    |
| status      | TransactionStatus | ACTIVE / COMPLETED                 |

---

## SOLID Principles Applied

| Principle | How It's Applied |
|-----------|-----------------|
| **S**ingle Responsibility | Each class has one job: `Vehicle` = data only, `FeeCalculationService` = fee only, `SpotAllocationService` = allocation only |
| **O**pen/Closed | Adding a new VehicleType only requires adding a case in `getRequiredSpotSize()` and `getRatePerHour()` — no other classes change |
| **L**iskov Substitution | All exceptions extend `ParkingLotException` and can be caught interchangeably |
| **I**nterface Segregation | Services are focused and small — they don't expose methods unrelated to their purpose |
| **D**ependency Inversion | `ParkingService` receives its dependencies via constructor (not `new`-ing them inside), making it easy to swap implementations |

---

## Concurrency Handling

### Problem
Without synchronization, two vehicles arriving simultaneously can both read a spot as "available" and both get assigned the same spot — a classic race condition.

### Solutions Used

1. **`ConcurrentHashMap`**: Thread-safe alternative to HashMap for all in-memory storage.

2. **`synchronized` methods** on `ParkingSpot.occupy()` and `ParkingSpot.free()`: Ensures that status transitions are atomic.

3. **`ReentrantLock`** in `SpotAllocationService.allocateSpot()`: Wraps the entire "find + mark" operation in a lock so only one thread can allocate at a time.

4. **`volatile` on `ParkingSpot.status`**: Ensures the latest value is always visible across threads (no stale cache reads).

---

## Fee Calculation Schedule

| Vehicle Type | Rate/Hour | Minimum Charge |
|--------------|-----------|----------------|
| Motorcycle   | ₹ 20      | 1 hour (₹20)  |
| Car          | ₹ 40      | 1 hour (₹40)  |
| Bus          | ₹ 80      | 1 hour (₹80)  |

**Billing increment**: Every started 15-minute block after the first hour is billed.

**Example** — Car parked for 95 minutes:  
→ Exceeds 60-min minimum ✓  
→ Round 95 → nearest 15 = 105 minutes  
→ 105 / 60 = 1.75 hours × ₹40 = **₹70.00**

---

## Design Patterns Used

| Pattern | Where | Why |
|---------|-------|-----|
| **Singleton** | `ParkingLot` | Only one parking lot exists |
| **Repository** | `ParkingSpotRepository`, `ParkingTicketRepository` | Separation of data access from business logic |
| **Service Layer** | `ParkingService`, `SpotAllocationService`, `FeeCalculationService` | Separation of business logic |
| **Dependency Injection** | `ParkingService` constructor | Decouples services; supports future testing/swapping |
