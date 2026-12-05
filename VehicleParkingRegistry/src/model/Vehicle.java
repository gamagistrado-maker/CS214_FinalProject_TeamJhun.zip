package model;

import java.util.Locale;
import java.util.Objects;

/**
 * Abstract base class representing a vehicle registered in the parking facility.
 * Encapsulates common vehicle attributes, validation rules, discount fee computation,
 * receipt formatting, and natural ordering by plate number.
 */
public abstract class Vehicle implements Payable, Comparable<Vehicle> {

    /** Minimum allowed parked duration in hours (exclusive of zero). */
    public static final double MIN_HOURS_PARKED = 0.0;

    /** Maximum allowed parked duration in hours (30 days). */
    public static final double MAX_HOURS_PARKED = 720.0;

    /** Maximum allowed discount rate (50%). */
    public static final double MAX_DISCOUNT_RATE = 0.50;

    /** Philippine Peso currency symbol. */
    protected static final String CURRENCY_SYMBOL = "\u20B1";

    private final String plateNumber;
    private String ownerName;
    private String slotNumber;
    private double hoursParked;
    private boolean currentlyParked;

    /**
     * Constructs a {@code Vehicle} with full parking status specification.
     *
     * @param plateNumber     the unique vehicle plate number (3-15 alphanumeric/hyphen characters)
     * @param ownerName       the registered owner or driver name
     * @param slotNumber      the assigned parking slot identifier (e.g., {@code C-01})
     * @param hoursParked     the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param currentlyParked {@code true} if the vehicle is currently occupying a slot,
     *                        {@code false} if checked out
     * @throws IllegalArgumentException if any argument fails domain validation
     */
    public Vehicle(String plateNumber, String ownerName, String slotNumber,
                   double hoursParked, boolean currentlyParked) {
        this.plateNumber = validatePlateNumber(plateNumber);
        setOwnerName(ownerName);
        setSlotNumber(slotNumber);
        setHoursParked(hoursParked);
        this.currentlyParked = currentlyParked;
    }

    /**
     * Overloaded constructor for newly parked vehicles, defaulting
     * {@code currentlyParked} to {@code true}.
     *
     * @param plateNumber the unique vehicle plate number
     * @param ownerName   the registered owner or driver name
     * @param slotNumber  the assigned parking slot identifier
     * @param hoursParked the duration parked in hours ({@code > 0} and {@code <= 720})
     * @throws IllegalArgumentException if any argument fails domain validation
     */
    public Vehicle(String plateNumber, String ownerName, String slotNumber, double hoursParked) {
        this(plateNumber, ownerName, slotNumber, hoursParked, true);
    }

    /**
     * Calculates the total base parking fee according to the specific vehicle subclass rules.
     *
     * @return the computed parking fee in Philippine Pesos
     */
    @Override
    public abstract double calculateFee();

    /**
     * Returns the display name of the concrete vehicle type (e.g., {@code Motorcycle}).
     *
     * @return the vehicle type label
     */
    public abstract String getVehicleType();

    /**
     * Returns a human-readable description of the subclass-specific option for UI display.
     *
     * @return the formatted extra option string
     */
    public abstract String getExtraOptionDisplay();

    /**
     * Returns the raw string representation of the subclass-specific option for CSV persistence.
     *
     * @return the CSV-ready extra option value
     */
    public abstract String getExtraOptionCsvValue();

    /**
     * Overloaded fee calculation that applies a validated percentage discount
     * between {@code 0.0} (0%) and {@code 0.50} (50%) inclusive.
     *
     * @param discountRate the discount rate expressed as a decimal (e.g., {@code 0.20} for 20%)
     * @return the discounted fee rounded to two decimal places
     * @throws IllegalArgumentException if {@code discountRate} is outside {@code [0.0, 0.50]}
     */
    public double calculateFee(double discountRate) {
        validateDiscountRate(discountRate);
        double discounted = calculateFee() * (1.0 - discountRate);
        return Math.round(discounted * 100.0) / 100.0;
    }

    /**
     * Generates a formatted receipt summary with an applied discount rate.
     *
     * @param discountRate the discount rate between {@code 0.0} and {@code 0.50}
     * @return a formatted multi-line receipt string
     * @throws IllegalArgumentException if {@code discountRate} is outside {@code [0.0, 0.50]}
     */
    public String getReceiptSummary(double discountRate) {
        validateDiscountRate(discountRate);
        return buildReceiptText(getExtraOptionDisplay(), discountRate);
    }

    /**
     * Returns the immutable plate number of this vehicle.
     *
     * @return the normalized uppercase plate number
     */
    public String getPlateNumber() {
        return plateNumber;
    }

    /**
     * Returns the owner or driver name associated with this vehicle.
     *
     * @return the owner name
     */
    public String getOwnerName() {
        return ownerName;
    }

    /**
     * Updates the owner or driver name after validating that it is non-blank and CSV-safe.
     *
     * @param ownerName the new owner or driver name
     * @throws IllegalArgumentException if {@code ownerName} is null, blank, exceeds 80 characters,
     *                                  or contains commas or line breaks
     */
    public final void setOwnerName(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name must not be blank.");
        }
        String cleaned = ownerName.trim();
        if (cleaned.contains(",") || cleaned.contains("\n") || cleaned.contains("\r")) {
            throw new IllegalArgumentException("Owner name must not contain commas or line breaks.");
        }
        if (cleaned.length() < 2 || cleaned.length() > 80) {
            throw new IllegalArgumentException("Owner name must be between 2 and 80 characters.");
        }
        this.ownerName = cleaned;
    }

    /**
     * Returns the assigned parking slot identifier.
     *
     * @return the normalized uppercase slot number
     */
    public String getSlotNumber() {
        return slotNumber;
    }

    /**
     * Updates the assigned parking slot identifier after validation.
     *
     * @param slotNumber the parking slot identifier (e.g., {@code M-01}, {@code C-05})
     * @throws IllegalArgumentException if {@code slotNumber} is invalid
     */
    public final void setSlotNumber(String slotNumber) {
        if (slotNumber == null || slotNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Slot number must not be blank.");
        }
        String normalized = slotNumber.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("^[A-Z0-9-]{2,15}$")) {
            throw new IllegalArgumentException(
                    "Slot number must be 2-15 characters (letters, digits, or hyphens only).");
        }
        this.slotNumber = normalized;
    }

    /**
     * Returns the number of hours the vehicle has been parked.
     *
     * @return hours parked
     */
    public double getHoursParked() {
        return hoursParked;
    }

    /**
     * Updates the duration parked in hours after enforcing valid parking limits.
     *
     * @param hoursParked the hours parked ({@code > 0} and {@code <= 720})
     * @throws IllegalArgumentException if {@code hoursParked} is NaN, infinite, {@code <= 0}, or {@code > 720}
     */
    public final void setHoursParked(double hoursParked) {
        if (!Double.isFinite(hoursParked) || hoursParked <= MIN_HOURS_PARKED || hoursParked > MAX_HOURS_PARKED) {
            throw new IllegalArgumentException(
                    "Hours parked must be greater than 0 and at most " + (int) MAX_HOURS_PARKED + ".");
        }
        this.hoursParked = Math.round(hoursParked * 100.0) / 100.0;
    }

    /**
     * Indicates whether this vehicle is currently occupying a parking slot.
     *
     * @return {@code true} if parked; {@code false} if already checked out
     */
    public boolean isCurrentlyParked() {
        return currentlyParked;
    }

    /**
     * Sets whether this vehicle is currently occupying a parking slot.
     *
     * @param currentlyParked {@code true} for active parked status; {@code false} for checked out
     */
    public void setCurrentlyParked(boolean currentlyParked) {
        this.currentlyParked = currentlyParked;
    }

    /**
     * Returns a formatted status label for display in tables and receipts.
     *
     * @return {@code "Parked"} or {@code "Checked Out"}
     */
    public String getStatusDisplay() {
        return currentlyParked ? "Parked" : "Checked Out";
    }

    /**
     * Serializes this vehicle record into a single CSV line suitable for persistence.
     *
     * @return a comma-separated representation of this vehicle
     */
    public String toCsvRow() {
        return String.join(",",
                getVehicleType(),
                plateNumber,
                ownerName,
                slotNumber,
                String.format(Locale.US, "%.2f", hoursParked),
                String.valueOf(currentlyParked),
                getExtraOptionCsvValue());
    }

    /**
     * Builds a standardized multi-line parking receipt string using the supplied rate detail line
     * and discount rate.
     *
     * @param breakdownDetail subclass-specific rate/add-on description
     * @param discountRate    discount rate in {@code [0.0, 0.50]}
     * @return formatted receipt summary
     */
    protected String buildReceiptText(String breakdownDetail, double discountRate) {
        double baseFee = calculateFee();
        double finalFee = calculateFee(discountRate);
        double discountAmount = Math.round((baseFee - finalFee) * 100.0) / 100.0;
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       VEHICLE PARKING RECEIPT          \n");
        sb.append("========================================\n");
        sb.append(String.format(Locale.US, "Plate Number : %s%n", plateNumber));
        sb.append(String.format(Locale.US, "Vehicle Type : %s%n", getVehicleType()));
        sb.append(String.format(Locale.US, "Owner Name   : %s%n", ownerName));
        sb.append(String.format(Locale.US, "Parking Slot : %s%n", slotNumber));
        sb.append(String.format(Locale.US, "Status       : %s%n", getStatusDisplay()));
        sb.append(String.format(Locale.US, "Hours Parked : %.2f hrs%n", hoursParked));
        sb.append(String.format(Locale.US, "Option/Tier  : %s%n", breakdownDetail));
        sb.append("----------------------------------------\n");
        sb.append(String.format(Locale.US, "Base Fee     : %s%.2f%n", CURRENCY_SYMBOL, baseFee));
        if (discountRate > 0.0) {
            sb.append(String.format(Locale.US, "Discount     : %.0f%% (-%s%.2f)%n",
                    discountRate * 100.0, CURRENCY_SYMBOL, discountAmount));
        }
        sb.append(String.format(Locale.US, "Total Due    : %s%.2f%n", CURRENCY_SYMBOL, finalFee));
        sb.append("========================================");
        return sb.toString();
    }

    /**
     * Validates a discount rate to ensure it falls within {@code [0.0, 0.50]}.
     *
     * @param discountRate the discount rate to validate
     * @throws IllegalArgumentException if the discount rate is out of bounds or non-finite
     */
    protected static void validateDiscountRate(double discountRate) {
        if (!Double.isFinite(discountRate) || discountRate < 0.0 || discountRate > MAX_DISCOUNT_RATE) {
            throw new IllegalArgumentException(
                    "Discount rate must be between 0.00 (0%) and 0.50 (50%).");
        }
    }

    private static String validatePlateNumber(String plateNumber) {
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number must not be blank.");
        }
        String normalized = plateNumber.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("^[A-Z0-9][A-Z0-9-]{1,13}[A-Z0-9]$")) {
            throw new IllegalArgumentException(
                    "Plate number must be 3-15 characters using letters, digits, or hyphens (e.g., ABC-1234).");
        }
        return normalized;
    }

    /**
     * Compares this vehicle with another vehicle lexicographically by plate number.
     *
     * @param other the other vehicle to compare against
     * @return negative, zero, or positive integer as this plate number precedes, equals, or follows {@code other}
     * @throws NullPointerException if {@code other} is null
     */
    @Override
    public int compareTo(Vehicle other) {
        Objects.requireNonNull(other, "Cannot compare to a null Vehicle.");
        return this.plateNumber.compareTo(other.plateNumber);
    }

    /**
     * Checks equality based on normalized plate number.
     *
     * @param obj the reference object with which to compare
     * @return {@code true} if {@code obj} is a {@code Vehicle} with the same plate number
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Vehicle other)) {
            return false;
        }
        return Objects.equals(this.plateNumber, other.plateNumber);
    }

    /**
     * Returns a hash code derived from the normalized plate number.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(plateNumber);
    }

    /**
     * Returns a concise single-line summary of this vehicle record.
     *
     * @return formatted vehicle summary
     */
    @Override
    public String toString() {
        return String.format(Locale.US, "%s [%s] - %s (Slot %s, %.2f hrs, %s, Fee: %s%.2f)",
                getVehicleType(), plateNumber, ownerName, slotNumber, hoursParked,
                getStatusDisplay(), CURRENCY_SYMBOL, calculateFee());
    }
}
