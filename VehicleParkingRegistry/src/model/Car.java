package model;

import java.util.Locale;

/**
 * Represents a passenger car parked in the facility.
 * Billing rate depends on size classification: &#8369;50.00/hour for {@code "Sedan"}
 * and &#8369;65.00/hour for {@code "SUV"}.
 */
public class Car extends Vehicle {

    /** Hourly parking rate for Sedan cars in Philippine Pesos. */
    public static final double SEDAN_HOURLY_RATE = 50.00;

    /** Hourly parking rate for SUV cars in Philippine Pesos. */
    public static final double SUV_HOURLY_RATE = 65.00;

    /** Valid vehicle size value for sedans. */
    public static final String SIZE_SEDAN = "Sedan";

    /** Valid vehicle size value for sport utility vehicles. */
    public static final String SIZE_SUV = "SUV";

    private String vehicleSize;

    /**
     * Constructs a {@code Car} with full status and size classification.
     *
     * @param plateNumber     the unique car plate number
     * @param ownerName       the owner or driver name
     * @param slotNumber      the assigned parking slot identifier
     * @param hoursParked     the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param currentlyParked {@code true} if currently parked; {@code false} if checked out
     * @param vehicleSize     the size classification ({@code "Sedan"} or {@code "SUV"})
     * @throws IllegalArgumentException if any validation fails
     */
    public Car(String plateNumber, String ownerName, String slotNumber,
               double hoursParked, boolean currentlyParked, String vehicleSize) {
        super(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked);
        setVehicleSize(vehicleSize);
    }

    /**
     * Overloaded constructor for newly parked cars, defaulting
     * {@code currentlyParked} to {@code true}.
     *
     * @param plateNumber the unique car plate number
     * @param ownerName   the owner or driver name
     * @param slotNumber  the assigned parking slot identifier
     * @param hoursParked the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param vehicleSize the size classification ({@code "Sedan"} or {@code "SUV"})
     * @throws IllegalArgumentException if any validation fails
     */
    public Car(String plateNumber, String ownerName, String slotNumber,
               double hoursParked, String vehicleSize) {
        this(plateNumber, ownerName, slotNumber, hoursParked, true, vehicleSize);
    }

    /**
     * Returns the car size classification ({@code "Sedan"} or {@code "SUV"}).
     *
     * @return the vehicle size
     */
    public String getVehicleSize() {
        return vehicleSize;
    }

    /**
     * Validates and sets the car size classification.
     * Accepts {@code "Sedan"} or {@code "SUV"} case-insensitively and normalizes casing.
     *
     * @param vehicleSize the size classification to set
     * @throws IllegalArgumentException if {@code vehicleSize} is null or neither {@code "Sedan"} nor {@code "SUV"}
     */
    public final void setVehicleSize(String vehicleSize) {
        if (vehicleSize == null) {
            throw new IllegalArgumentException("Vehicle size must be 'Sedan' or 'SUV'.");
        }
        String trimmed = vehicleSize.trim();
        if (SIZE_SEDAN.equalsIgnoreCase(trimmed)) {
            this.vehicleSize = SIZE_SEDAN;
        } else if (SIZE_SUV.equalsIgnoreCase(trimmed)) {
            this.vehicleSize = SIZE_SUV;
        } else {
            throw new IllegalArgumentException("Vehicle size must be 'Sedan' or 'SUV', got: " + vehicleSize);
        }
    }

    /**
     * Returns the applicable hourly rate based on the car's size.
     *
     * @return {@code 65.00} for SUV or {@code 50.00} for Sedan
     */
    public double getHourlyRate() {
        return SIZE_SUV.equals(vehicleSize) ? SUV_HOURLY_RATE : SEDAN_HOURLY_RATE;
    }

    /**
     * Calculates the car parking fee:
     * {@code hoursParked * 50.00} for Sedan or {@code hoursParked * 65.00} for SUV.
     *
     * @return the computed fee rounded to two decimal places
     */
    @Override
    public double calculateFee() {
        double fee = getHoursParked() * getHourlyRate();
        return Math.round(fee * 100.0) / 100.0;
    }

    /**
     * Generates the car-specific receipt summary with zero discount.
     *
     * @return the formatted receipt summary
     */
    @Override
    public String getReceiptSummary() {
        return getReceiptSummary(0.0);
    }

    /**
     * Generates the car-specific receipt summary showing size tier and hourly rate.
     *
     * @param discountRate the discount rate between {@code 0.0} and {@code 0.50}
     * @return the formatted receipt summary
     * @throws IllegalArgumentException if {@code discountRate} is outside {@code [0.0, 0.50]}
     */
    @Override
    public String getReceiptSummary(double discountRate) {
        validateDiscountRate(discountRate);
        return buildReceiptText(getExtraOptionDisplay(), discountRate);
    }

    /**
     * Returns {@code "Car"} as the vehicle type identifier.
     *
     * @return {@code "Car"}
     */
    @Override
    public String getVehicleType() {
        return "Car";
    }

    /**
     * Returns a display-friendly description of the car size and hourly rate.
     *
     * @return formatted car size tier description
     */
    @Override
    public String getExtraOptionDisplay() {
        return String.format(Locale.US, "Size: %s (%s%.2f/hr)",
                vehicleSize, CURRENCY_SYMBOL, getHourlyRate());
    }

    /**
     * Returns {@code "Sedan"} or {@code "SUV"} for CSV storage.
     *
     * @return the normalized vehicle size string
     */
    @Override
    public String getExtraOptionCsvValue() {
        return vehicleSize;
    }
}
