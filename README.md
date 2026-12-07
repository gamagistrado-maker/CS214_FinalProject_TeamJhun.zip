# Vehicle Parking Registry

**Demo and walkthrough video:** [Watch Project Walkthrough (Placeholder Link)](https://www.youtube.com/watch?v=XXXXXXXXXXX)

## Team Information

| Field | Details |
| :--- | :--- | 
| **Course** | CS 214 - Object-Oriented Programming |
| **Section** | CS2A (BS Computer Science, Camarines Sur Polytechnic Colleges) |
| **Academic Year** | AY 2026-2027 |
| **Instructor** | Allan O. Ibo, Jr., MSc |
| **Project #5** | Vehicle Parking Registry |

| Team Member | Role | Primary Focus |
| :--- | :--- | :--- |
| **Gary Luis Ramos Magistrado** | Lead Developer — Model & Architecture | OOP hierarchy (`Payable`, `Vehicle`, `Motorcycle`, `Tricycle`, `Car`), custom exceptions, polymorphic billing, `ConsoleTest`, and SRS |
| **Mathew Sebastian T. Monay** | Swing GUI Developer | MainWindow, ParkVehicleDialog, EditCheckoutDialog, table sorting/filtering, UI validation, and GUI testing.|
| **Mar Jhun Goleta** | Core Logic & Integration Developer | Core parking operations, vehicle parking and checkout logic, integration of storage and GUI, end-to-end testing, and error handling.

---

## About the Project

**Vehicle Parking Registry** is a standalone Java 21 LTS and Java Swing desktop application built using only the standard JDK class library (`javax.swing.*`, `java.awt.*`, `java.io.*`, `java.util.*`). It simulates day-to-day parking booth operations for a 30-slot facility serving **Motorcycles**, **Tricycles**, and **Cars (Sedan / SUV)**, complete with polymorphic fee calculation, percentage discount previews, official text receipts, live search and filtering, and fault-tolerant CSV persistence.

---

## Features

- **Three Vehicle Classifications with Distinct Billing Rules:**
  - **Motorcycle:** &#8369;20.00/hour + optional &#8369;10.00 flat Helmet Locker fee.
  - **Tricycle:** &#8369;30.00/hour + optional &#8369;15.00 flat Sidecar Cover fee.
  - **Car:** &#8369;50.00/hour for **Sedan** or &#8369;65.00/hour for **SUV**.
- **Dynamic 3-Screen Swing Interface:**
  - `MainWindow` dashboard with KPI cards (`Occupied Slots X / 30`, Total Records, and polymorphic Total Revenue), live search bar, vehicle type and status dropdown filters, and a sortable `JTable`.
  - `ParkVehicleDialog` modal form that dynamically switches the subclass option widget (`CardLayout`) when choosing Motorcycle, Tricycle, or Car.
  - `EditCheckoutDialog` modal form for editing owner/slot/hours/options, previewing 0%–50% discounts via overloaded `calculateFee(double)`, checking vehicles out, and viewing formatted receipts (`getReceiptSummary()`).
- **Custom Checked Exceptions & Strict Validation:** Enforces unique plate numbers (`DuplicatePlateNumberException`), 30-slot active parking limit (`ParkingFullException`), lookup safety (`VehicleNotFoundException`), and bounds checks (`0 < hours <= 720`, `0.0 <= discountRate <= 0.50`).
- **Resilient CSV Persistence:** Reads and writes `data/vehicles.csv` with `BufferedReader` and `BufferedWriter` inside `try-with-resources`, automatically creates missing `data/` directories on first launch, skips malformed CSV lines without crashing, and alerts the user via `getLastLoadWarnings()`.
- **Backup CSV Export:** Exports a clean snapshot of all current records to any user-chosen CSV file using `JFileChooser`.

---

## OOP Concepts Used

| OOP Pillar | Implementation in `VehicleParkingRegistry` | Files / Symbols |
| :--- | :--- | :--- |
| **Encapsulation** | All fields across every class are `private`; `plateNumber` is `private final`; constructors and setters validate plate syntax, owner name, slot format, hours (`0 < h <= 720`), car size (`"Sedan"` / `"SUV"`), and discount rate (`0.0–0.50`). | `Vehicle`, `Motorcycle`, `Tricycle`, `Car`, `FileParkingStore` |
| **Inheritance** | `Motorcycle`, `Tricycle`, and `Car` inherit shared attributes, validation, and receipt builders from abstract `Vehicle` via `extends Vehicle` and `super(...)`. | `Vehicle` -> `Motorcycle`, `Tricycle`, `Car` |
| **Polymorphism** | Subclasses `@Override calculateFee()` and `getReceiptSummary()`. `Vehicle` overloads constructors and `calculateFee(double discountRate)`. `MainWindow` and `FileParkingStore` process `List<Vehicle>` loops using dynamic dispatch. | `MainWindow.updateSummaryMetrics()`, `FileParkingStore.calculateTotalRevenue()` |
| **Abstraction** | `Vehicle` is `public abstract class` declaring `abstract double calculateFee()`; `Payable` and `ParkingStore` define clean contracts that decouple the Swing GUI from CSV storage mechanics. | `Payable`, `Vehicle`, `ParkingStore`, `FileParkingStore` |
| **Exception Handling** | Three checked exceptions (`extends Exception`) plus `try-with-resources`, per-line `try/catch` recovery, and explicit `try/catch/finally` blocks with friendly `JOptionPane` dialogs. | `DuplicatePlateNumberException`, `ParkingFullException`, `VehicleNotFoundException` |

---

## How to Run

### Prerequisites
- **Java Development Kit (JDK) 21 LTS** installed and configured on your system `PATH` (`javac -version` and `java -version` should report Java 21).

### Option A: Command Line (`javac` / `java`)
Open a terminal inside the `VehicleParkingRegistry/` root directory:

1. **Compile all packages:**
   ```bash
   javac -d out src/exceptions/*.java src/model/*.java src/storage/*.java src/gui/*.java src/*.java
   ```
   *(On Windows PowerShell, if wildcards are expanded per-folder or via `Get-ChildItem`, the same command works cleanly in Git Bash/CMD or PowerShell when paths resolve.)*

2. **Run the automated verification suite (`ConsoleTest`):**
   ```bash
   java -cp out ConsoleTest
   ```

3. **Launch the Swing Desktop GUI (`Main`):**
   ```bash
   java -cp out Main
   ```

### Option B: NetBeans / Java IDE
1. Open NetBeans (or IntelliJ IDEA / Eclipse / VS Code with Java Extension Pack) with **JDK 21** selected as the project platform.
2. Create or open a **Java with Ant / Plain Java** project pointing to `VehicleParkingRegistry/src` as the Source Package Folder and `VehicleParkingRegistry` as the working directory (so `data/vehicles.csv` resolves relative to project root).
3. Run `Main.java` to open the Swing application, or run `ConsoleTest.java` to execute the automated test harness.

---

## How to Use

### Screen 1: Main Registry Dashboard (`MainWindow`)
- Launch the app to inspect the live table of parked and checked-out vehicles along with the **Occupied Slots (`X / 30`)**, **Total Registered Vehicles**, and **Total Registry Revenue** summary cards.
- Use the **Search (Plate / Owner)** box and the **Vehicle Type** / **Status** dropdowns to filter records in real time, or click any column header to sort.
- Reference screenshot: `screenshots/main-window.png` *(capture and save after launching GUI)*.

### Screen 2: Park New Vehicle (`ParkVehicleDialog`)
- Click **Park Vehicle** on the bottom action bar.
- Choose **Motorcycle**, **Tricycle**, or **Car**; the subclass option row automatically switches to **Include Helmet Locker**, **Include Sidecar Cover**, or **Sedan / SUV**.
- Enter a unique plate number (e.g., `NGA-4021`), owner name, slot number, and hours parked, verify the live **Estimated Fee**, and click **Park Vehicle** to save.
- Reference screenshot: `screenshots/park-vehicle-dialog.png` *(capture and save after launching GUI)*.

### Screen 3: Edit Record, Discount Preview & Check-Out (`EditCheckoutDialog`)
- Select any vehicle row in the table and click **Edit / Check-Out** (or double-click the row).
- Update owner details, slot number, hours parked, or subclass options, and optionally test a discount (`0` to `50` percent) to preview the updated **Total Due**.
- Click **Preview Receipt** to inspect the breakdown, **Save Changes** to update without checking out, or **Check Out & Receipt** to set status to `Checked Out`, free the slot, and generate the official receipt.
- Reference screenshot: `screenshots/edit-checkout-dialog.png` *(capture and save after launching GUI)*.

---

## Data Files

- **`data/vehicles.csv`**: Stores all vehicle records in 7-column UTF-8 CSV format:
  ```csv
  type,plateNumber,ownerName,slotNumber,hoursParked,currentlyParked,extraOption
  ```
- On startup, if `data/` or `data/vehicles.csv` does not exist, `FileParkingStore` creates them automatically with the header line.
- If any row in `data/vehicles.csv` is malformed, `FileParkingStore.load()` skips the corrupted row, loads all valid rows, and informs the user via a startup warning dialog.
- All records bundled in `data/vehicles.csv` use 100% synthetic Philippine plate numbers and fictional names.

---

## Project Structure

```text
VehicleParkingRegistry/
  src/
    model/
      Payable.java
      Vehicle.java
      Motorcycle.java
      Tricycle.java
      Car.java
    exceptions/
      DuplicatePlateNumberException.java
      ParkingFullException.java
      VehicleNotFoundException.java
    storage/
      ParkingStore.java
      FileParkingStore.java
    gui/
      MainWindow.java
      ParkVehicleDialog.java
      EditCheckoutDialog.java
    ConsoleTest.java
    Main.java
  data/
    vehicles.csv
  screenshots/
    .gitkeep
  SRS.md
  README.md
```

---

## Known Limitations

- Maximum active capacity is fixed at **30 slots** (`ParkingStore.MAX_CAPACITY`) unless constructed with a custom `FileParkingStore(File, int)` capacity in code.
- Simple comma-delimited CSV persistence prohibits commas inside owner names (enforced cleanly via input validation).
- Single-user local desktop storage; concurrent multi-terminal writes to the same CSV file are not locked across multiple JVM processes.
- Fee computation uses manually entered `hoursParked` rather than real-time system clock entry/exit timestamps.

---

## Contribution Log

| Date | Contributor | Summary of Work |
| :--- | :--- | :--- |
| 2026-11-17 | Gary Luis Ramos Magistrado | Implemented `exceptions`, `model`, `storage`, and `gui` packages, `Main.java`, `ConsoleTest.java`, sample `data/vehicles.csv`, `SRS.md`, and `README.md`. |
| 2026-12-7 | Mathew Sebastian T. Monay | MainWindow, ParkVehicleDialog, EditCheckoutDialog, table sorting/filtering, UI validation, and GUI testing.|
| 2026-12-7 | Mar Jhun Goleta | Core parking operations, vehicle parking and checkout logic, integration of storage and GUI, end-to-end testing, and error handling.
| TBD | Team Members | Peer review, live Swing UI screenshot capture, and final presentation demo recording. |

---

## Credits and Sources

- Course project specification provided by **Allan O. Ibo, Jr., MSc** (CS 214 - Object-Oriented Programming, CSPC).
- Built exclusively with the official **Oracle / OpenJDK 21 Java SE API** (`java.base`, `java.desktop`). No third-party libraries or external assets were used.

---

## Statement of Originality

I/We declare that this `VehicleParkingRegistry` source code, documentation, and verification suite represent original academic work prepared for CS 214 (Object-Oriented Programming) at Camarines Sur Polytechnic Colleges, adhering to institutional academic integrity standards and using solely synthetic sample data.
