# Software Requirements Specification (SRS)
## Vehicle Parking Registry (`VehicleParkingRegistry`)

- **Course:** CS 214 - Object-Oriented Programming (Section CS2A)
- **Program / Institution:** BS Computer Science, Camarines Sur Polytechnic Colleges
- **Instructor:** Allan O. Ibo, Jr., MSc
- **Lead Developer:** Gary Luis Ramos Magistrado
- **Academic Year:** 2026–2027
- **Version:** 1.0
- **Date:** November 17, 2026

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional, non-functional, architectural, user interface, and data persistence requirements for **Vehicle Parking Registry** (`VehicleParkingRegistry`), a standalone desktop application developed in Java 21 LTS and Java Swing for CS 214 (Object-Oriented Programming, Project #5). It serves as the authoritative design and verification contract for developers, reviewers, and the course instructor.

### 1.2 Scope
`VehicleParkingRegistry` manages vehicle entry, slot occupancy tracking, polymorphic fee calculation, record editing, checkout receipt generation, search/filtering, and CSV file persistence for a local parking facility with a maximum active capacity of **30 slots**. The system supports three concrete vehicle classifications—**Motorcycle**, **Tricycle**, and **Car** (Sedan and SUV)—without relying on external databases, third-party libraries, or network connectivity.

### 1.3 Definitions, Acronyms, and Abbreviations
| Term / Acronym | Definition |
| :--- | :--- |
| **CS 214** | Object-Oriented Programming course at Camarines Sur Polytechnic Colleges |
| **CSV** | Comma-Separated Values plain-text tabular file format (`data/vehicles.csv`) |
| **EDT** | Swing Event Dispatch Thread responsible for thread-safe GUI updates |
| **FR / NFR** | Functional Requirement / Non-Functional Requirement |
| **JDK 21 LTS** | Java Development Kit 21 Long-Term Support |
| **OOP** | Object-Oriented Programming (Encapsulation, Inheritance, Polymorphism, Abstraction) |
| **PHP / &#8369;** | Philippine Peso currency |
| **SRS** | Software Requirements Specification |
| **Swing** | Standard Java Foundation Classes (`javax.swing.*`) GUI widget toolkit |

### 1.4 References
1. CS 214 Final Project #5 Specification — *Vehicle Parking Registry*, Camarines Sur Polytechnic Colleges.
2. Oracle Java Platform, Standard Edition 21 API Specification (`java.base`, `java.desktop`).
3. IEEE Std 830-1998 — *Recommended Practice for Software Requirements Specifications* (adapted structure).

---

## 2. Overall Description

### 2.1 User Roles
The application is designed for two operational roles at a single desktop workstation:

| Role | Description | Primary Capabilities |
| :--- | :--- | :--- |
| **Parking Attendant** | Frontline gate/booth operator managing incoming and outgoing vehicles. | Register newly parked vehicles (`ParkVehicleDialog`), search and filter active slots (`MainWindow`), update hours parked or options, compute discounted totals, check out departing vehicles, and print/view formatted receipts (`EditCheckoutDialog`). |
| **Parking Administrator** | Facility supervisor overseeing capacity, pricing totals, and audit records. | Monitor occupied slot ratios (`X / 30`) and total polymorphic revenue, sort registry columns, delete erroneous or archived records, reload/verify damaged CSV recovery warnings, and export backup CSV snapshots (`Export Backup CSV`). |

### 2.2 Operating Environment, Assumptions, and Constraints
- **Runtime & Toolchain:** JDK 21 LTS (`javac` / `java`) with standard JDK modules only (`javax.swing.*`, `java.awt.*`, `java.io.*`, `java.nio.charset.*`, `java.util.*`).
- **Zero External Dependencies:** No external `.jar` files, Maven/Gradle libraries, ORMs, SQL databases, or internet/REST calls are permitted.
- **Storage Constraint:** All persistent state is stored locally in `data/vehicles.csv` using UTF-8 `BufferedReader` and `BufferedWriter` inside `try-with-resources` blocks. Missing `data/` directories or CSV files must be created automatically on startup.
- **Capacity Constraint:** Active occupied parking slots (`currentlyParked == true`) are strictly capped at **30** (`ParkingStore.MAX_CAPACITY = 30`). Checked-out records (`currentlyParked == false`) remain in the registry for revenue reporting and historical lookup without consuming an active slot.
- **Privacy & Synthetic Data Constraint:** All sample records, documentation examples, and screenshots must use 100% fictional owner names and fake Philippine plate numbers (e.g., `ABC-1234`, `MTR-9012`, `TRC-3456`).

---

## 3. System Features and Requirements

### 3.1 Functional Requirements

| ID | Requirement Statement | Priority |
| :--- | :--- | :--- |
| **FR-01** | The system **shall** automatically initialize the `data/` directory and `data/vehicles.csv` file on startup if either does not exist, without crashing. | High |
| **FR-02** | The system **shall** load vehicle records from `data/vehicles.csv` on startup and recover cleanly from corrupted lines by skipping invalid rows, logging line-specific error reasons in `getLastLoadWarnings()`, and alerting the user in the GUI. | High |
| **FR-03** | The system **shall** allow users to register and park a new `Motorcycle`, `Tricycle`, or `Car` via `ParkVehicleDialog`, dynamically adapting the form control to Helmet Locker, Sidecar Cover, or Sedan/SUV size. | High |
| **FR-04** | The system **shall** enforce unique normalized uppercase plate numbers across all records and throw `DuplicatePlateNumberException` (displayed via a friendly error dialog) when a duplicate plate is entered. | High |
| **FR-05** | The system **shall** enforce a maximum active parking capacity of 30 vehicles (`currentlyParked == true`) and throw `ParkingFullException` when attempting to park or reactivate a 31st active vehicle. | High |
| **FR-06** | The system **shall** validate all inputs at both model setters and GUI dialogs, rejecting empty fields, invalid plate/slot formats, non-numeric hours, `hoursParked <= 0`, `hoursParked > 720`, and commas/line breaks in owner names. | High |
| **FR-07** | The system **shall** compute fees polymorphically via overridden `calculateFee()` methods: `Motorcycle` at &#8369;20.00/hr (+&#8369;10.00 flat if Helmet Locker), `Tricycle` at &#8369;30.00/hr (+&#8369;15.00 flat if Sidecar Cover), and `Car` at &#8369;50.00/hr (`Sedan`) or &#8369;65.00/hr (`SUV`). | High |
| **FR-08** | The system **shall** compute discounted fees using the overloaded `calculateFee(double discountRate)` method, accepting only rates in `[0.0, 0.50]` (0%–50%) and rejecting invalid discount inputs. | Medium |
| **FR-09** | The system **shall** display all registered vehicles in a sortable 8-column `JTable` (`Plate Number`, `Vehicle Type`, `Owner Name`, `Slot`, `Hours Parked`, `Status`, `Extra Option`, `Computed Fee`) with numeric sorting for hours and fees. | High |
| **FR-10** | The system **shall** provide live search filtering by plate number, owner name, or slot combined with dropdown filters for vehicle type (`All Types`, `Motorcycle`, `Tricycle`, `Car`) and parking status (`All Statuses`, `Parked`, `Checked Out`). | Medium |
| **FR-11** | The system **shall** display live KPI summary metrics for Occupied Slots (`X / 30`), Total Registered Vehicles, and Total Registry Revenue computed across a `List<Vehicle>` via polymorphic dispatch. | High |
| **FR-12** | The system **shall** allow users to edit an existing vehicle's owner name, slot number, hours parked, parked status, and subclass-specific option via `EditCheckoutDialog` and persist changes immediately to CSV. | High |
| **FR-13** | The system **shall** allow users to check out an active vehicle (`currentlyParked = false`) and display a formatted monospaced receipt generated by the subclass's overridden `getReceiptSummary()` / `getReceiptSummary(double)` method. | High |
| **FR-14** | The system **shall** allow users to delete a selected vehicle record after confirmation, refresh the registry from disk, and export a backup CSV snapshot to a user-selected location via `JFileChooser`. | Medium |

### 3.2 Use Cases

#### Use Case Diagram
```mermaid
flowchart LR
    Attendant(["Parking Attendant"])
    Admin(["Parking Administrator"])

    subgraph VPR["Vehicle Parking Registry System"]
        UC1(["UC-01: Park New Vehicle"])
        UC2(["UC-02: Search, Filter & Sort Registry"])
        UC3(["UC-03: Edit Vehicle Details & Apply Discount"])
        UC4(["UC-04: Check Out Vehicle & Print Receipt"])
        UC5(["UC-05: Delete Vehicle Record"])
        UC6(["UC-06: Export Backup CSV"])
        UC7(["UC-07: Load CSV & Recover Damaged Lines"])
    end

    Attendant --> UC1
    Attendant --> UC2
    Attendant --> UC3
    Attendant --> UC4
    Admin --> UC2
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
```

#### Written Use Case Specifications

##### Use Case 1: UC-01 — Park New Vehicle
- **Actor:** Parking Attendant
- **Goal:** Register an arriving Motorcycle, Tricycle, or Car into an available parking slot and save it to CSV storage.
- **Preconditions:** Application is running; `MainWindow` is visible; fewer than 30 vehicles currently have `currentlyParked = true`.
- **Main Steps:**
  1. Attendant clicks **Park Vehicle** on `MainWindow`.
  2. System opens modal `ParkVehicleDialog` defaulting to `Motorcycle`.
  3. Attendant selects the vehicle type (`Motorcycle`, `Tricycle`, or `Car`).
  4. System dynamically switches the option control (`Helmet Locker` checkbox, `Sidecar Cover` checkbox, or `Sedan`/`SUV` combo box) and updates the live fee preview.
  5. Attendant enters Plate Number, Owner Name, Slot Number, Hours Parked, and selects the subclass option.
  6. Attendant clicks **Park Vehicle** to submit.
  7. System validates fields, instantiates the corresponding `Vehicle` subclass, invokes `parkingStore.add(vehicle)` and `parkingStore.save()`, closes the dialog, and refreshes `MainWindow` table and KPI cards.
- **Alternative Flows:**
  - *A1 (Validation Error):* Empty fields, malformed plate/slot, or `hoursParked <= 0` / `> 720` throws `IllegalArgumentException`; system shows an error `JOptionPane` and keeps the dialog open for correction.
  - *A2 (Duplicate Plate):* Plate matches an existing record; `parkingStore.add()` throws `DuplicatePlateNumberException`; system alerts the attendant without modifying storage.
  - *A3 (Parking Full):* Active parked count equals 30; `parkingStore.add()` throws `ParkingFullException`; system displays a full-capacity alert.
- **Related FRs:** FR-03, FR-04, FR-05, FR-06, FR-07, FR-11.

##### Use Case 2: UC-04 — Check Out Vehicle & Generate Receipt
- **Actor:** Parking Attendant
- **Goal:** Finalize hours parked, optionally apply an authorized discount (0%–50%), mark the vehicle as checked out, free its active slot, and view the formatted receipt.
- **Preconditions:** At least one vehicle exists in the table; attendant has selected the departing vehicle row.
- **Main Steps:**
  1. Attendant selects a vehicle in `MainWindow` and clicks **Edit / Check-Out** (or double-clicks the row).
  2. System opens `EditCheckoutDialog` pre-populated with the selected vehicle's fields and subclass option.
  3. Attendant adjusts `Hours Parked` if needed and enters a `Discount (%)` between `0` and `50`.
  4. System recalculates and displays Base Fee (`calculateFee()`) and Total Due (`calculateFee(discountRate)`).
  5. Attendant clicks **Check Out & Receipt**.
  6. System builds an updated `Vehicle` instance with `currentlyParked = false`, calls `parkingStore.update(...)` and `parkingStore.save()`, displays the monospaced receipt from `getReceiptSummary(discountRate)`, and refreshes `MainWindow` (decrementing Occupied Slots by 1).
- **Alternative Flows:**
  - *A1 (No Selection):* Clicking **Edit / Check-Out** with no row selected displays a friendly prompt asking the user to choose a row first.
  - *A2 (Invalid Discount):* Discount outside `0`–`50%` or non-numeric triggers `IllegalArgumentException` and shows an error dialog before saving.
  - *A3 (Preview Only):* Attendant clicks **Preview Receipt** to inspect the formatted breakdown without committing checkout.
- **Related FRs:** FR-06, FR-07, FR-08, FR-12, FR-13.

##### Use Case 3: UC-07 — Load CSV & Recover Damaged Lines
- **Actor:** Parking Administrator (or System on Startup / Refresh)
- **Goal:** Load all valid persisted vehicle records from `data/vehicles.csv` while isolating and reporting any corrupted lines without crashing.
- **Preconditions:** Application starts (`Main.main`) or administrator clicks **Refresh** on `MainWindow`.
- **Main Steps:**
  1. System calls `parkingStore.load()`.
  2. `FileParkingStore` ensures `data/` and `data/vehicles.csv` exist, creating them with a CSV header if absent.
  3. `FileParkingStore` opens `data/vehicles.csv` with `BufferedReader` inside `try-with-resources` and reads line by line.
  4. Each non-header line is parsed inside a per-line `try/catch` block into `Motorcycle`, `Tricycle`, or `Car`.
  5. Valid vehicles are added to memory; `MainWindow` updates the table and KPI summary.
  6. If `getLastLoadWarnings()` is non-empty, `MainWindow.showLoadWarningsIfPresent()` displays a warning dialog listing every skipped line number and reason.
- **Alternative Flows:**
  - *A1 (Damaged Row):* A row has wrong column count, invalid numeric hours, unknown vehicle type, invalid boolean flag, or duplicate plate; `FileParkingStore` catches the exception, appends a descriptive warning to `lastLoadWarnings`, and continues parsing subsequent lines.
  - *A2 (First Startup / Missing File):* `data/vehicles.csv` does not exist; `ensureStorageReady()` creates `data/` and writes the CSV header cleanly with zero warnings.
- **Related FRs:** FR-01, FR-02, FR-06, FR-14.

### 3.3 Non-Functional Requirements

| ID | Category | Measurable Requirement |
| :--- | :--- | :--- |
| **NFR-01** | **Persistence & Portability** | All vehicle records shall persist across restarts in UTF-8 CSV format (`data/vehicles.csv`) using only `java.io.BufferedReader` and `BufferedWriter` inside `try-with-resources`, runnable on any OS with JDK 21 LTS without external dependencies. |
| **NFR-02** | **Reliability & Fault Tolerance** | 100% of malformed CSV rows (bad column counts, non-numeric values, out-of-range hours, unknown vehicle types) shall be skipped without crashing, with line numbers and reasons reported in `getLastLoadWarnings()`. Invalid GUI inputs shall never print raw stack traces to the user. |
| **NFR-03** | **Performance** | Loading, parsing, filtering, and rendering up to 500 registry rows (including 30 active capacity slots) shall complete in under 200 ms on standard desktop hardware, with live keystroke search updating immediately on the EDT. |
| **NFR-04** | **Data Privacy** | Zero real personal names, real phone numbers, real addresses, or real vehicle registration plates shall be stored in sample data, tests, or documentation; all sample fixtures shall use fictional names and synthetic Philippine plate patterns. |
| **NFR-05** | **Maintainability & Documentation** | Every public class, interface, custom exception, constructor, and method across all packages shall include complete Javadoc (`/** ... */`) with `@param`, `@return`, and `@throws` tags, and GUI classes shall contain zero file I/O or fee business formulas. |
| **NFR-06** | **Usability & Separation of Concerns** | The GUI shall adhere strictly to a thin presentation layer depending only on the `ParkingStore` interface, using descriptive component names and providing clear validation feedback, keyboard-accessible default actions, and readable tabular formatting. |

---

## 4. System Architecture and Design

### 4.1 UML Class Diagram
```mermaid
classDiagram
    class Payable {
        <<interface>>
        +calculateFee() double
        +getReceiptSummary() String
    }

    class Vehicle {
        <<abstract>>
        -plateNumber : String
        -ownerName : String
        -slotNumber : String
        -hoursParked : double
        -currentlyParked : boolean
        +Vehicle(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked)
        +Vehicle(plateNumber, ownerName, slotNumber, hoursParked)
        +calculateFee()* double
        +calculateFee(discountRate : double) double
        +getReceiptSummary(discountRate : double) String
        +getVehicleType()* String
        +getExtraOptionDisplay()* String
        +getExtraOptionCsvValue()* String
        +toCsvRow() String
        +compareTo(other : Vehicle) int
    }

    class Motorcycle {
        +HOURLY_RATE : double = 20.00
        +HELMET_LOCKER_FEE : double = 10.00
        -hasHelmetLocker : boolean
        +Motorcycle(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked, hasHelmetLocker)
        +Motorcycle(plateNumber, ownerName, slotNumber, hoursParked, hasHelmetLocker)
        +calculateFee() double
        +getReceiptSummary() String
        +getReceiptSummary(discountRate : double) String
    }

    class Tricycle {
        +HOURLY_RATE : double = 30.00
        +SIDECAR_COVER_FEE : double = 15.00
        -hasSidecarCover : boolean
        +Tricycle(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked, hasSidecarCover)
        +Tricycle(plateNumber, ownerName, slotNumber, hoursParked, hasSidecarCover)
        +calculateFee() double
        +getReceiptSummary() String
        +getReceiptSummary(discountRate : double) String
    }

    class Car {
        +SEDAN_HOURLY_RATE : double = 50.00
        +SUV_HOURLY_RATE : double = 65.00
        -vehicleSize : String
        +Car(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked, vehicleSize)
        +Car(plateNumber, ownerName, slotNumber, hoursParked, vehicleSize)
        +calculateFee() double
        +getReceiptSummary() String
        +getReceiptSummary(discountRate : double) String
    }

    class ParkingStore {
        <<interface>>
        +MAX_CAPACITY : int = 30
        +add(vehicle : Vehicle) void
        +update(vehicle : Vehicle) void
        +delete(plateNumber : String) void
        +findByPlate(plateNumber : String) Vehicle
        +search(query : String, typeFilter : String) List~Vehicle~
        +findAll() List~Vehicle~
        +save() void
        +load() void
        +exportBackup(destinationFile : File) void
        +getLastLoadWarnings() List~String~
        +getOccupiedSlotCount() int
        +getMaxCapacity() int
        +calculateTotalRevenue() double
        +calculateActiveParkedRevenue() double
    }

    class FileParkingStore {
        -dataFile : File
        -maxCapacity : int
        -vehicles : List~Vehicle~
        -lastLoadWarnings : List~String~
        +FileParkingStore()
        +FileParkingStore(filePath : String)
        +FileParkingStore(dataFile : File, maxCapacity : int)
        +add(vehicle : Vehicle) void
        +update(vehicle : Vehicle) void
        +delete(plateNumber : String) void
        +findByPlate(plateNumber : String) Vehicle
        +search(query : String, typeFilter : String) List~Vehicle~
        +findAll() List~Vehicle~
        +save() void
        +load() void
        +exportBackup(destinationFile : File) void
        +getLastLoadWarnings() List~String~
    }

    class DuplicatePlateNumberException {
        -plateNumber : String
        +DuplicatePlateNumberException(plateNumber : String)
        +DuplicatePlateNumberException(plateNumber : String, message : String)
        +getPlateNumber() String
    }

    class ParkingFullException {
        -maxCapacity : int
        +ParkingFullException(maxCapacity : int)
        +ParkingFullException(maxCapacity : int, message : String)
        +getMaxCapacity() int
    }

    class VehicleNotFoundException {
        -plateNumber : String
        +VehicleNotFoundException(plateNumber : String)
        +VehicleNotFoundException(plateNumber : String, message : String)
        +getPlateNumber() String
    }

    class MainWindow {
        -parkingStore : ParkingStore
        -vehicleTable : JTable
        -searchField : JTextField
        -typeFilterComboBox : JComboBox
        +MainWindow(parkingStore : ParkingStore)
        +refreshRegistryView() void
        +showLoadWarningsIfPresent() void
    }

    class ParkVehicleDialog {
        -parkingStore : ParkingStore
        -vehicleAdded : boolean
        +ParkVehicleDialog(owner : JFrame, parkingStore : ParkingStore)
        +isVehicleAdded() boolean
    }

    class EditCheckoutDialog {
        -parkingStore : ParkingStore
        -targetVehicle : Vehicle
        -changesSaved : boolean
        +EditCheckoutDialog(owner : JFrame, parkingStore : ParkingStore, targetVehicle : Vehicle)
        +isChangesSaved() boolean
    }

    class Main {
        +main(args : String[]) void
    }

    Payable <|.. Vehicle
    Vehicle <|-- Motorcycle
    Vehicle <|-- Tricycle
    Vehicle <|-- Car
    ParkingStore <|.. FileParkingStore
    FileParkingStore o-- Vehicle : manages
    FileParkingStore ..> DuplicatePlateNumberException : throws
    FileParkingStore ..> ParkingFullException : throws
    FileParkingStore ..> VehicleNotFoundException : throws
    MainWindow --> ParkingStore : depends on
    MainWindow ..> ParkVehicleDialog : opens
    MainWindow ..> EditCheckoutDialog : opens
    ParkVehicleDialog --> ParkingStore : uses
    EditCheckoutDialog --> ParkingStore : uses
    EditCheckoutDialog --> Vehicle : edits
    Main ..> FileParkingStore : creates
    Main ..> MainWindow : launches
```

### 4.2 Swing UI Wireframes

#### Screen 1: `MainWindow` (`JFrame`)
```text
+---------------------------------------------------------------------------------------------------+
|  Vehicle Parking Registry                                                                         |
|  Motorcycle, Tricycle & Car Parking Operations Dashboard                                          |
+---------------------------------------------------------------------------------------------------+
|  +---------------------------+  +---------------------------+  +-------------------------------+  |
|  | Occupied Slots (Active)   |  | Total Registered Vehicles |  | Total Registry Revenue        |  |
|  | 5 / 30                    |  | 8                         |  | P1,290.00                     |  |
|  +---------------------------+  +---------------------------+  +-------------------------------+  |
|                                                                                                   |
|  [ Search (Plate / Owner): [________________]  Vehicle Type: [All Types v]  Status: [All v] [Clr] ]
|                                                                                                   |
|  +---------------------------------------------------------------------------------------------+  |
|  | Plate No. | Type       | Owner Name         | Slot | Hours   | Status      | Extra Option...|  |
|  |-----------|------------|--------------------|------|---------|-------------|----------------|  |
|  | MTR-9012  | Motorcycle | Mateo Mendoza      | M-01 | 2.50 hrs| Parked      | Helmet Locker..|  |
|  | ABC-1234  | Car        | Camille Villanueva | C-01 | 4.00 hrs| Parked      | Size: Sedan... |  |
|  | TRC-3456  | Tricycle   | Danilo Bautista    | T-01 | 3.00 hrs| Parked      | Sidecar Cover..|  |
|  | XYZ-5678  | Car        | Rafael Navarro     | C-02 | 1.50 hrs| Checked Out | Size: SUV...   |  |
|  +---------------------------------------------------------------------------------------------+  |
|                                                                                                   |
|  [ Park Vehicle ]  [ Edit / Check-Out ]  [ Delete Selected ]  [ Export Backup CSV ]  [ Refresh ]  |
|  Showing 8 of 8 vehicle record(s).                                                                |
+---------------------------------------------------------------------------------------------------+
```

| Component (`MainWindow`) | Type | Behavior |
| :--- | :--- | :--- |
| `occupiedSlotsValueLabel` | `JLabel` | Displays `occupiedSlots / 30`; turns red when facility reaches max capacity (30). |
| `totalRevenueValueLabel` | `JLabel` | Computes sum across `List<Vehicle>` via polymorphic `vehicle.calculateFee()` loop. |
| `searchField` | `JTextField` | Filters rows live on every keystroke (`DocumentListener`) by plate, owner, or slot. |
| `typeFilterComboBox` | `JComboBox` | Filters by `All Types`, `Motorcycle`, `Tricycle`, or `Car`. |
| `statusFilterComboBox` | `JComboBox` | Filters by `All Statuses`, `Parked`, or `Checked Out`. |
| `vehicleTable` | `JTable` | Auto-sortable 8-column table with numeric sorting on Hours & Fee; double-click opens edit/checkout. |
| `parkVehicleButton` | `JButton` | Opens modal `ParkVehicleDialog` and refreshes table/KPIs if a record was added. |
| `editCheckoutButton` | `JButton` | Opens modal `EditCheckoutDialog` for the selected table row. |
| `deleteSelectedButton` | `JButton` | Prompts confirmation via `JOptionPane`, deletes record via `parkingStore.delete()`, and saves CSV. |
| `exportBackupButton` | `JButton` | Opens `JFileChooser` and calls `parkingStore.exportBackup(file)`. |
| `refreshButton` | `JButton` | Reloads `data/vehicles.csv`, updates view, and displays any damaged-line warnings. |

#### Screen 2: `ParkVehicleDialog` (`JDialog`)
```text
+--------------------------------------------------+
| Park New Vehicle                             [X] |
+--------------------------------------------------+
|  Vehicle Type:   [ Motorcycle               v ]  |
|  Plate Number:   [ MTR-9012                   ]  |
|  Owner Name:     [ Mateo Mendoza              ]  |
|  Slot Number:    [ M-01                       ]  |
|  Hours Parked:   [ 2.5                        ]  |
|  Vehicle Option: [x] Include Helmet Locker       |
|                  (switches to Sidecar Cover or   |
|                   Sedan/SUV dropdown dynamically)  |
|  Estimated Fee:  P60.00                          |
|                                                  |
|                      [ Cancel ]  [ Park Vehicle ]|
+--------------------------------------------------+
```

| Component (`ParkVehicleDialog`) | Type | Behavior |
| :--- | :--- | :--- |
| `vehicleTypeComboBox` | `JComboBox` | Switches between `Motorcycle`, `Tricycle`, and `Car`, flipping `CardLayout` option panel. |
| `plateNumberField`, `ownerNameField`, `slotNumberField`, `hoursParkedField` | `JTextField` | Captures vehicle metadata; empty/invalid formats show friendly `JOptionPane` errors. |
| `helmetLockerCheckBox` / `sidecarCoverCheckBox` / `vehicleSizeComboBox` | `JCheckBox` / `JComboBox` | Subclass-specific control shown via `dynamicOptionPanel` (`CardLayout`). |
| `estimatedFeeLabel` | `JLabel` | Live preview computed via temporary model `Vehicle.calculateFee()`. |
| `parkSaveButton` | `JButton` | Calls `parkingStore.add(...)` and `parkingStore.save()`, catching `DuplicatePlateNumberException` and `ParkingFullException`. |

#### Screen 3: `EditCheckoutDialog` (`JDialog`)
```text
+--------------------------------------------------------+
| Edit / Check-Out Vehicle - ABC-1234                [X] |
+--------------------------------------------------------+
|  Plate Number:              ABC-1234                   |
|  Vehicle Type:              Car                        |
|  Owner Name:                [ Camille Villanueva     ] |
|  Slot Number:               [ C-01                   ] |
|  Hours Parked:              [ 4.00                   ] |
|  Parking Status:            [x] Currently Parked       |
|  Car Size Tier:             [ Sedan                v ] |
|  Discount (% [0-50]):       [ 20                     ] |
|  Base Fee:                  P200.00                    |
|  Total Due (After Discount):P160.00                    |
|                                                        |
|  [Preview Receipt] [Save Changes] [Check Out & Receipt]|
|                                              [Cancel]  |
+--------------------------------------------------------+
```

| Component (`EditCheckoutDialog`) | Type | Behavior |
| :--- | :--- | :--- |
| `ownerNameField`, `slotNumberField`, `hoursParkedField`, `currentlyParkedCheckBox` | `JTextField` / `JCheckBox` | Edits mutable fields while keeping `plateNumber` immutable. |
| Subclass control (`helmetLockerCheckBox`, `sidecarCoverCheckBox`, or `vehicleSizeComboBox`) | `JCheckBox` / `JComboBox` | Instantiated dynamically based on runtime subclass (`instanceof`). |
| `discountPercentField` | `JTextField` | Accepts `0`–`50` percent, converted to `[0.0, 0.50]` and validated via `calculateFee(discountRate)`. |
| `baseFeeValueLabel`, `discountedFeeValueLabel` | `JLabel` | Live display of base vs. discounted fees from `Vehicle`. |
| `previewReceiptButton` | `JButton` | Displays monospaced receipt generated by `getReceiptSummary(discountRate)`. |
| `saveChangesButton` | `JButton` | Persists edits without forcing checkout. |
| `checkoutVehicleButton` | `JButton` | Forces `currentlyParked = false`, updates & saves CSV, shows official receipt dialog, and closes. |

### 4.3 Screen Navigation Map
```mermaid
flowchart TD
    Startup["Main.main()"] -->|"Loads data/vehicles.csv"| MainWin["MainWindow (Registry Dashboard)"]
    MainWin -->|"Corrupted CSV lines found"| WarnDlg["Warning Dialog (Skipped Lines)"]
    WarnDlg --> MainWin

    MainWin -->|"Click Park Vehicle"| ParkDlg["ParkVehicleDialog (Modal)"]
    ParkDlg -->|"Save Success"| MainWin
    ParkDlg -->|"Validation / Duplicate / Full Error"| ParkErr["Error JOptionPane"]
    ParkErr --> ParkDlg
    ParkDlg -->|"Cancel / Close"| MainWin

    MainWin -->|"Click Edit / Check-Out or Double-Click Row"| EditDlg["EditCheckoutDialog (Modal)"]
    EditDlg -->|"Preview Receipt"| RcptDlg["Monospaced Receipt Dialog"]
    RcptDlg --> EditDlg
    EditDlg -->|"Save Changes"| MainWin
    EditDlg -->|"Check Out & Receipt"| CheckoutRcpt["Official Receipt Dialog"]
    CheckoutRcpt --> MainWin
    EditDlg -->|"Validation / Capacity Error"| EditErr["Error JOptionPane"]
    EditErr --> EditDlg
    EditDlg -->|"Cancel / Close"| MainWin

    MainWin -->|"Click Delete Selected"| DelConfirm["Delete Confirmation Dialog"]
    DelConfirm -->|"Yes / No"| MainWin

    MainWin -->|"Click Export Backup CSV"| FileChooser["JFileChooser Save Dialog"]
    FileChooser -->|"Save / Cancel"| MainWin
```

### 4.4 Data Dictionary and File Schema (`data/vehicles.csv`)
The persistence file uses UTF-8 encoding with a single header row followed by 7 comma-separated columns per vehicle record:

`type,plateNumber,ownerName,slotNumber,hoursParked,currentlyParked,extraOption`

| Column # | Field Name | Data Type | Constraints & Validation Rules | Example Values |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `type` | `String` | Must match `Motorcycle`, `Tricycle`, or `Car` (case-insensitive). | `Motorcycle`, `Tricycle`, `Car` |
| 2 | `plateNumber` | `String` | Unique immutable identifier; 3–15 chars matching `^[A-Z0-9][A-Z0-9-]{1,13}[A-Z0-9]$`. | `MTR-9012`, `ABC-1234` |
| 3 | `ownerName` | `String` | Non-blank, 2–80 chars; commas and line breaks prohibited. | `Mateo Mendoza`, `Camille Villanueva` |
| 4 | `slotNumber` | `String` | Non-blank, 2–15 chars matching `^[A-Z0-9-]{2,15}$`. | `M-01`, `C-01`, `T-01` |
| 5 | `hoursParked` | `double` | Finite decimal `> 0.0` and `<= 720.0`, formatted with 2 decimals. | `2.50`, `4.00`, `6.00` |
| 6 | `currentlyParked` | `boolean` | Strict `true` (active parked slot) or `false` (checked out). | `true`, `false` |
| 7 | `extraOption` | `String` | Subclass-specific value: `true`/`false` for Motorcycle (`hasHelmetLocker`) and Tricycle (`hasSidecarCover`); `Sedan`/`SUV` for Car (`vehicleSize`). | `true`, `false`, `Sedan`, `SUV` |

#### Sample CSV Rows (5 Sample Records)
```csv
type,plateNumber,ownerName,slotNumber,hoursParked,currentlyParked,extraOption
Motorcycle,MTR-9012,Mateo Mendoza,M-01,2.50,true,true
Car,ABC-1234,Camille Villanueva,C-01,4.00,true,Sedan
Tricycle,TRC-3456,Danilo Bautista,T-01,3.00,true,true
Car,XYZ-5678,Rafael Navarro,C-02,1.50,false,SUV
Motorcycle,MTR-4410,Clarissa Soriano,M-02,5.00,true,false
```

---

## Appendix A: Glossary
- **Active Slot:** A parking record whose `currentlyParked` flag is `true`, counting toward the 30-slot facility limit.
- **Damaged Line Recovery:** Fault-tolerant CSV parsing behavior where corrupted lines are isolated inside a per-line `try/catch`, skipped, recorded in `lastLoadWarnings`, and reported without halting valid record loading.
- **Dynamic Dispatch (Runtime Polymorphism):** Java's mechanism for invoking the concrete subclass's overridden `calculateFee()` or `getReceiptSummary()` implementation when iterating over a `List<Vehicle>` or `Payable` reference.
- **Thin GUI:** Architectural separation ensuring `gui/` classes handle only user interaction and display, delegating all fee rules to `model/` and all persistence to `storage/`.

---

## Appendix B: Traceability Matrix

| Req ID | Implementing Java Classes & Methods | Verification Method |
| :--- | :--- | :--- |
| **FR-01** | `FileParkingStore.ensureStorageReady()`, `FileParkingStore.load()`, `Main.main()` | `ConsoleTest` + Manual fresh startup check |
| **FR-02** | `FileParkingStore.load()`, `FileParkingStore.getLastLoadWarnings()`, `MainWindow.showLoadWarningsIfPresent()` | `ConsoleTest.testPersistenceAndDamagedLineRecovery()` |
| **FR-03** | `ParkVehicleDialog` (`vehicleTypeComboBox`, `dynamicOptionPanel`), `Motorcycle`, `Tricycle`, `Car` | `ConsoleTest` + GUI Park flow |
| **FR-04** | `DuplicatePlateNumberException`, `FileParkingStore.add()`, `Vehicle.equals()` | `ConsoleTest.testCustomExceptionsAndCapacityEnforcement()` |
| **FR-05** | `ParkingFullException`, `ParkingStore.MAX_CAPACITY`, `FileParkingStore.add()`, `FileParkingStore.update()` | `ConsoleTest.testCustomExceptionsAndCapacityEnforcement()` |
| **FR-06** | `Vehicle` validating constructor/setters (`setOwnerName`, `setSlotNumber`, `setHoursParked`), `Car.setVehicleSize()`, GUI dialog validation | `ConsoleTest.testEncapsulationAndSetterValidation()` |
| **FR-07** | `Payable.calculateFee()`, `Motorcycle.calculateFee()`, `Tricycle.calculateFee()`, `Car.calculateFee()` | `ConsoleTest.testPolymorphicFeeCalculationAndReceipts()` |
| **FR-08** | `Vehicle.calculateFee(double discountRate)`, `Vehicle.validateDiscountRate()`, `EditCheckoutDialog.parseDiscountRate()` | `ConsoleTest.testOverloadedDiscountCalculations()` |
| **FR-09** | `MainWindow` (`vehicleTable`, `vehicleTableModel`, `configureTableColumnRenderers()`) | GUI inspection & column sorting check |
| **FR-10** | `FileParkingStore.search()`, `MainWindow` (`searchField`, `typeFilterComboBox`, `statusFilterComboBox`) | GUI live search & dropdown filter check |
| **FR-11** | `MainWindow.updateSummaryMetrics()`, `FileParkingStore.calculateTotalRevenue()` | `ConsoleTest` + GUI KPI check |
| **FR-12** | `EditCheckoutDialog.handleSave(false)`, `FileParkingStore.update()`, `FileParkingStore.save()` | GUI edit & persistence check |
| **FR-13** | `EditCheckoutDialog.handleSave(true)`, `Motorcycle/Tricycle/Car.getReceiptSummary()`, `Vehicle.getReceiptSummary(double)` | `ConsoleTest` + GUI checkout receipt check |
| **FR-14** | `MainWindow.handleDeleteSelectedAction()`, `handleRefreshAction()`, `handleExportBackupAction()`, `FileParkingStore.exportBackup()` | GUI delete, refresh, and backup export check |
| **NFR-01** | `FileParkingStore.load()`, `save()`, `exportBackup()` (`BufferedReader`/`BufferedWriter` in `try-with-resources`) | `ConsoleTest.testPersistenceAndDamagedLineRecovery()` |
| **NFR-02** | `FileParkingStore.load()` per-line `try/catch` + `finally`, GUI `JOptionPane` error handling | `ConsoleTest` + GUI invalid input check |
| **NFR-03** | `FileParkingStore` `ArrayList` + single-pass `BufferedReader` and EDT `DocumentListener` | `ConsoleTest` execution timing |
| **NFR-04** | `data/vehicles.csv`, `ConsoleTest.java`, `SRS.md`, `README.md` | Manual audit for 100% synthetic data |
| **NFR-05** | Javadoc (`/** ... */`) across all 15 `.java` source files; zero I/O or fee math in `gui/` | Code inspection & compilation check |
| **NFR-06** | `MainWindow`, `ParkVehicleDialog`, `EditCheckoutDialog` referencing `ParkingStore` interface | Code inspection |

---

## Appendix C: Team Roles and Contributions

| Member Name | Assigned Role | Primary Responsibilities |
| :--- | :--- | :--- |
| **Gary Luis Ramos Magistrado** | **Model & Architecture Lead** | Designed package architecture, `Payable` interface, abstract `Vehicle`, subclasses (`Motorcycle`, `Tricycle`, `Car`), custom checked exceptions, polymorphic fee/discount logic, `ConsoleTest`, and core SRS architecture. |
| **Teammate 2 (TBD — Group Member)** | **Storage & Persistence Lead** | Co-designed `ParkingStore` interface, `FileParkingStore` CSV read/write via `BufferedReader`/`BufferedWriter`, damaged-line recovery warnings, and sample CSV dataset verification. |
| **Teammate 3 (TBD — Group Member)** | **Swing GUI & Integration Lead** | Co-developed `MainWindow`, `ParkVehicleDialog`, and `EditCheckoutDialog`, Swing table sorting/filtering, wireframe validation, and UI testing. |
| **Teammate 4 (TBD — Group Member)** | **QA & Documentation Lead** | Compiled traceability matrix, verified Javadoc coverage across all classes, tested edge-case validation dialogs, and finalized `README.md` and screenshots. |
