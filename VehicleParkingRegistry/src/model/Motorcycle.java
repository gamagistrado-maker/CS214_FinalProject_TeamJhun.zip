package model;

import java.util.Locale;

/**
 * Represents a motorcycle parked in the facility.
 * Billing rate is &#8369;20.00 per hour plus an optional &#8369;10.00 flat helmet locker fee.
 */
public class Motorcycle extends Vehicle {

    /** Hourly parking rate for motorcycles in Philippine Pesos. */
    public static final double HOURLY_RATE = 20.00;

    /** Flat fee for using the helmet locker service in Philippine Pesos. */
    public static final double HELMET_LOCKER_FEE = 10.00;

    private boolean hasHelmetLocker;

    /**
     * Constructs a {@code Motorcycle} with full status and helmet locker selection.
     *
     * @param plateNumber     the unique motorcycle plate number
     * @param ownerName       the owner or rider name
     * @param slotNumber      the assigned parking slot identifier
     * @param hoursParked     the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param currentlyParked {@code true} if currently parked; {@code false} if checked out
     * @param hasHelmetLocker {@code true} if the rider rented a helmet locker
     * @throws IllegalArgumentException if any base vehicle validation fails
     */
    public Motorcycle(String plateNumber, String ownerName, String slotNumber,
                      double hoursParked, boolean currentlyParked, boolean hasHelmetLocker) {
        super(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked);
        this.hasHelmetLocker = hasHelmetLocker;
    }

    /**
     * Overloaded constructor for newly parked motorcycles, defaulting
     * {@code currentlyParked} to {@code true}.
     *
     * @param plateNumber     the unique motorcycle plate number
     * @param ownerName       the owner or rider name
     * @param slotNumber      the assigned parking slot identifier
     * @param hoursParked     the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param hasHelmetLocker {@code true} if the rider rented a helmet locker
     * @throws IllegalArgumentException if any base vehicle validation fails
     */
    public Motorcycle(String plateNumber, String ownerName, String slotNumber,
                      double hoursParked, boolean hasHelmetLocker) {
        this(plateNumber, ownerName, slotNumber, hoursParked, true, hasHelmetLocker);
    }

    /**
     * Returns whether this motorcycle uses a helmet locker.
     *
     * @return {@code true} if helmet locker is enabled; {@code false} otherwise
     */
    public boolean isHasHelmetLocker() {
        return hasHelmetLocker;
    }

    /**
     * Updates whether this motorcycle uses a helmet locker.
     *
     * @param hasHelmetLocker {@code true} to include the flat helmet locker fee
     */
    public void setHasHelmetLocker(boolean hasHelmetLocker) {
        this.hasHelmetLocker = hasHelmetLocker;
    }

    /**
     * Calculates the motorcycle parking fee:
     * {@code hoursParked * 20.00 + (hasHelmetLocker ? 10.00 : 0.0)}.
     *
     * @return the computed fee rounded to two decimal places
     */
    @Override
    public double calculateFee() {
        double fee = (getHoursParked() * HOURLY_RATE) + (hasHelmetLocker ? HELMET_LOCKER_FEE : 0.0);
        return Math.round(fee * 100.0) / 100.0;
    }

    /**
     * Generates the motorcycle-specific receipt summary with zero discount.
     *
     * @return the formatted receipt summary
     */
    @Override
    public String getReceiptSummary() {
        return getReceiptSummary(0.0);
    }

    /**
     * Generates the motorcycle-specific receipt summary showing hourly rate and locker add-on.
     *
     * @param discountRate the discount rate between {@code 0.0} and {@code 0.50}
     * @return the formatted receipt summary
     * @throws IllegalArgumentException if {@code discountRate} is outside {@code [0.0, 0.50]}
     */
    @Override
    public String getReceiptSummary(double discountRate) {
        validateDiscountRate(discountRate);
        String detail = String.format(Locale.US, "%s%.2f/hr | %s",
                CURRENCY_SYMBOL, HOURLY_RATE, getExtraOptionDisplay());
        return buildReceiptText(detail, discountRate);
    }

    /**
     * Returns {@code "Motorcycle"} as the vehicle type identifier.
     *
     * @return {@code "Motorcycle"}
     */
    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }

    /**
     * Returns a display-friendly description of the helmet locker option.
     *
     * @return formatted helmet locker option description
     */
    @Override
    public String getExtraOptionDisplay() {
        return hasHelmetLocker
                ? "Helmet Locker: Yes (+" + CURRENCY_SYMBOL + "10.00)"
                : "Helmet Locker: No";
    }

    /**
     * Returns the boolean string representation of {@code hasHelmetLocker} for CSV storage.
     *
     * @return {@code "true"} or {@code "false"}
     */
    @Override
    public String getExtraOptionCsvValue() {
        return String.valueOf(hasHelmetLocker);
    }
}
