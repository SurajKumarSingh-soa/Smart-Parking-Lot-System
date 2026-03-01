# Setup Instructions — Smart Parking Lot System

## Prerequisites

- **Java 8 or higher** installed on your machine.
- A terminal / command prompt (Windows CMD, PowerShell, or Terminal on Mac/Linux).

---

## Step 1: Verify Java Installation

Open a terminal and run:

```bash
java -version
javac -version
```

You should see something like:
```
java version "17.0.x" ...
javac 17.0.x
```

If not installed, download from: https://www.oracle.com/java/technologies/downloads/

---

## Step 2: Navigate to the Project Root

Open a terminal and go to the project folder:

```bash
cd "c:\Users\Subhojit\OneDrive\Desktop\Smart Parking Lot System"
```

---

## Step 3: Create the Output Directory

```bash
mkdir out
```

---

## Step 4: Compile All Java Files

Run this single command from the project root to compile everything:

### Windows (PowerShell / CMD):
```bash
javac -d out src\com\smartparking\enums\*.java src\com\smartparking\exception\*.java src\com\smartparking\model\*.java src\com\smartparking\repository\*.java src\com\smartparking\service\*.java src\com\smartparking\Main.java
```

### Mac / Linux:
```bash
javac -d out src/com/smartparking/enums/*.java src/com/smartparking/exception/*.java src/com/smartparking/model/*.java src/com/smartparking/repository/*.java src/com/smartparking/service/*.java src/com/smartparking/Main.java
```

If no errors appear, compilation was successful.

---

## Step 5: Run the Application

```bash
java -cp out com.smartparking.Main
```

You should see:
```
╔═══════════════════════════════════════════╗
║       SMART PARKING LOT SYSTEM            ║
║       Initializing...                     ║
╚═══════════════════════════════════════════╝
✔ Parking Lot: CityCenter Parking
✔ Total Spots : 30 (3 floors × 10 spots/floor)
✔ System is READY.
```

---

## Sample Test Session

1. **Park a Car**: Choose option 1 → enter plate `DL5C1234` → choose `2` (Car)
2. **Note the Ticket ID** shown (e.g., `TKT-A1B2C3D4`)
3. **View Availability**: Choose option 3 → MEDIUM spots will show one less
4. **View Ticket**: Choose option 4 → enter the ticket ID
5. **Exit Vehicle**: Choose option 2 → enter the ticket ID → fee will be shown
6. **Run Concurrency Demo**: Choose option 5 → watch 8 vehicles park simultaneously

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `javac: command not found` | Java is not installed or not on PATH |
| `error: file not found` | Make sure you are in the correct project root directory |
| `error: package does not exist` | Compile in the correct order (enums first, then models, etc.) — the command in Step 4 handles this automatically |
