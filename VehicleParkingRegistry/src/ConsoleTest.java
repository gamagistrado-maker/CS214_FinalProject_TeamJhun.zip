import exceptions.DuplicatePlateNumberException;
import exceptions.ParkingFullException;
import exceptions.VehicleNotFoundException;
import model.Car;
import model.Motorcycle;
import model.Payable;
import model.Tricycle;
import model.Vehicle;
import storage.FileParkingStore;
import storage.ParkingStore;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Console-based automated verification harness for the Vehicle Parking Registry.
 * Tests OOP inheritance, polymorphism, overloaded fee calculations, encapsulation
 * validation, checked custom exceptions, CSV persistence, and damaged-line recovery.
 */
public class ConsoleTest {

    private static int passedCount = 0;

    /**
     * Prevents instantiation of this test runner class.
     */
    private ConsoleTest() {
    }

    /**
     * Executes all automated unit, exception, and persistence verification tests.
     *
     * @param args optional command-line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("=== VehicleParkingRegistry Console Verification ===");
        try {
            testPolymorphicFeeCalculationAndReceipts();
            testOverloadedDiscountCalculations();
            testEncapsulationAndSetterValidation();
            testCustomExceptionsAndCapacityEnforcement();
            testPersistenceAndDamagedLineRecovery();
            System.out.println("\nALL CHECKS PASSED (" + passedCount + " assertions verified).");
        } catch (Exception ex) {
            System.err.println("\nTEST SUITE FAILED: " + ex.getMessage());
            ex.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void testPolymorphicFeeCalculationAndReceipts() {
        System.out.println("\n[1] Testing subclass creation and polymorphic List<Vehicle> loop...");
        List<Vehicle> fleet = new ArrayList<>();

        // Uses both 5-arg overloaded constructors (currentlyParked=true) and 6-arg constructors
        Vehicle motoWithLocker = new Motorcycle("MTR-9012", "Mateo Mendoza", "M-01", 3.0, true);
        Vehicle trikeWithCover = new Tricycle("TRC-3456", "Danilo Bautista", "T-02", 2.0, true);
        Vehicle carSedan = new Car("ABC-1234", "Camille Villanueva", "C-01", 4.0, false, "Sedan");
        Vehicle carSuv = new Car("XYZ-5678", "Rafael Navarro", "C-02", 2.0, "SUV");

        fleet.add(carSuv);
        fleet.add(motoWithLocker);
        fleet.add(carSedan);
        fleet.add(trikeWithCover);

        // Expected fees:
        // Motorcycle: 3 * 20 + 10 = 70.00
        // Tricycle:   2 * 30 + 15 = 75.00
        // Sedan Car:  4 * 50      = 200.00
        // SUV Car:    2 * 65      = 130.00
        // Total: 475.00
        double polymorphicTotal = 0.0;
        for (Vehicle v : fleet) {
            Payable payable = v;
            polymorphicTotal += payable.calculateFee();
            assertCondition(v.getReceiptSummary().contains(v.getPlateNumber()),
                    "Receipt summary must include plate number for " + v.getPlateNumber());
        }
        assertClose(475.00, polymorphicTotal, "Polymorphic List<Vehicle> total revenue");

        Collections.sort(fleet);
        assertCondition("ABC-1234".equals(fleet.get(0).getPlateNumber()),
                "Comparable sorting places ABC-1234 first");
    }

    private static void testOverloadedDiscountCalculations() {
        System.out.println("[2] Testing overloaded calculateFee(double discountRate)...");
        Car suv = new Car("SUV-1001", "Lorna Castillo", "C-03", 4.0, "SUV");
        assertClose(260.00, suv.calculateFee(), "Base SUV fee for 4 hours");
        assertClose(208.00, suv.calculateFee(0.20), "20% discounted SUV fee");
        assertClose(130.00, suv.calculateFee(0.50), "50% maximum discounted SUV fee");

        assertThrowsIllegalArgument(() -> suv.calculateFee(-0.05), "Negative discount rate");
        assertThrowsIllegalArgument(() -> suv.calculateFee(0.55), "Discount rate exceeding 0.50");
    }

    private static void testEncapsulationAndSetterValidation() {
        System.out.println("[3] Testing encapsulation and setter/constructor validation...");
        Motorcycle moto = new Motorcycle("MTR-1122", "Paolo Aquino", "M-04", 2.5, false);

        assertThrowsIllegalArgument(() -> moto.setOwnerName("   "), "Blank owner name");
        assertThrowsIllegalArgument(() -> moto.setOwnerName("Bad, Owner"), "Owner name with comma");
        assertThrowsIllegalArgument(() -> moto.setHoursParked(0.0), "Zero hours parked");
        assertThrowsIllegalArgument(() -> moto.setHoursParked(-3.0), "Negative hours parked");
        assertThrowsIllegalArgument(() -> moto.setHoursParked(721.0), "Hours parked > 720");
        assertThrowsIllegalArgument(() -> new Car("BAD", "Valid Owner", "C-01", 2.0, "Truck"),
                "Invalid Car size");
        assertThrowsIllegalArgument(() -> new Motorcycle("", "Valid Owner", "M-01", 1.0, false),
                "Blank plate number");

        moto.setHoursParked(5.0);
        moto.setHasHelmetLocker(true);
        assertClose(110.00, moto.calculateFee(), "Updated motorcycle fee (5 * 20 + 10)");
    }

    private static void testCustomExceptionsAndCapacityEnforcement()
            throws DuplicatePlateNumberException, ParkingFullException, VehicleNotFoundException {
        System.out.println("[4] Testing DuplicatePlateNumberException, ParkingFullException, and VehicleNotFoundException...");
        File dummyFile = new File("data", "console_capacity_check_unused.csv");
        ParkingStore store = new FileParkingStore(dummyFile, ParkingStore.MAX_CAPACITY);

        store.add(new Car("CAP-0001", "Test Driver 1", "C-01", 2.0, "Sedan"));
        boolean caughtDuplicate = false;
        try {
            store.add(new Motorcycle("cap-0001", "Duplicate Driver", "M-01", 1.0, false));
        } catch (DuplicatePlateNumberException ex) {
            caughtDuplicate = true;
        }
        assertCondition(caughtDuplicate, "DuplicatePlateNumberException thrown on duplicate plate");

        for (int i = 2; i <= ParkingStore.MAX_CAPACITY; i++) {
            String plate = String.format("CAP-%04d", i);
            String slot = String.format("S-%02d", i);
            store.add(new Motorcycle(plate, "Driver " + i, slot, 1.0, false));
        }
        assertCondition(store.getOccupiedSlotCount() == ParkingStore.MAX_CAPACITY,
                "Occupied slot count reaches max capacity of " + ParkingStore.MAX_CAPACITY);

        boolean caughtFull = false;
        try {
            store.add(new Car("CAP-0031", "Overflow Driver", "C-31", 1.0, "SUV"));
        } catch (ParkingFullException ex) {
            caughtFull = true;
        }
        assertCondition(caughtFull, "ParkingFullException thrown on 31st parked vehicle");

        boolean caughtNotFound = false;
        try {
            store.findByPlate("NON-EXISTENT");
        } catch (VehicleNotFoundException ex) {
            caughtNotFound = true;
        }
        assertCondition(caughtNotFound, "VehicleNotFoundException thrown for missing plate");

        // Checked-out vehicles should still be registerable even when active slots are full
        store.add(new Tricycle("HIS-0099", "Past Driver", "T-99", 2.0, false, false));
        assertCondition(store.findAll().size() == 31, "Checked-out vehicle allowed without taking active slot");
    }

    private static void testPersistenceAndDamagedLineRecovery()
            throws IOException, DuplicatePlateNumberException, ParkingFullException {
        System.out.println("[5] Testing CSV save, corrupted line injection, and FileParkingStore recovery...");
        File tempCsv = File.createTempFile("vpr_damaged_recovery_", ".csv");
        try {
            FileParkingStore writerStore = new FileParkingStore(tempCsv, ParkingStore.MAX_CAPACITY);
            writerStore.add(new Motorcycle("MTR-5501", "Marites Santos", "M-05", 2.0, true));
            writerStore.add(new Tricycle("TRC-5502", "Ernesto Reyes", "T-04", 3.0, false, true));
            writerStore.add(new Car("CAR-5503", "Beatriz Ramos", "C-08", 4.5, "SUV"));
            writerStore.save();

            // Inject deliberately corrupted lines alongside the saved valid rows
            try (BufferedWriter appender = new BufferedWriter(
                    new FileWriter(tempCsv, StandardCharsets.UTF_8, true))) {
                appender.write("Car,CORRUPT-01,Missing Columns");
                appender.newLine();
                appender.write("Motorcycle,CORRUPT-02,Bad Hours,M-09,notANumber,true,false");
                appender.newLine();
                appender.write("Spaceship,CORRUPT-03,Unknown Type,X-01,2.0,true,warp");
                appender.newLine();
                appender.write("Car,CORRUPT-04,Hours Over Limit,C-10,999.0,true,Sedan");
                appender.newLine();
            }

            FileParkingStore readerStore = new FileParkingStore(tempCsv, ParkingStore.MAX_CAPACITY);
            readerStore.load();

            List<Vehicle> loaded = readerStore.findAll();
            List<String> warnings = readerStore.getLastLoadWarnings();

            assertCondition(loaded.size() == 3,
                    "All 3 valid records survived damaged-line recovery (found " + loaded.size() + ")");
            assertCondition(warnings.size() == 4,
                    "All 4 corrupted lines were skipped and reported in getLastLoadWarnings() (found "
                            + warnings.size() + ")");
            System.out.println("    Recovered warnings sample: " + warnings.get(0));
        } finally {
            if (tempCsv.exists() && !tempCsv.delete()) {
                tempCsv.deleteOnExit();
            }
        }
    }

    private static void assertCondition(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + label);
        }
        passedCount++;
        System.out.println("  [PASS] " + label);
    }

    private static void assertClose(double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(label + " -> expected " + expected + " but got " + actual);
        }
        passedCount++;
        System.out.println("  [PASS] " + label + " (" + actual + ")");
    }

    private static void assertThrowsIllegalArgument(Runnable action, String label) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            passedCount++;
            System.out.println("  [PASS] Rejected invalid input: " + label);
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException for: " + label);
    }
}
