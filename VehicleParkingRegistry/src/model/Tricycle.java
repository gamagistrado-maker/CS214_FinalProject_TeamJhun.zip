package model;

import java.util.Locale;

/**
 * Represents a tricycle parked in the facility.
 * Billing rate is &#8369;30.00 per hour plus an optional &#8369;15.00 flat sidecar cover fee.
 */
public class Tricycle extends Vehicle {

    /** Hourly parking rate for tricycles in Philippine Pesos. */
    public static final double HOURLY_RATE = 30.00;

    /** Flat fee for using a protective sidecar cover in Philippine Pesos. */
    public static final double SIDECAR_COVER_FEE = 15.00;

    private boolean hasSidecarCover;

    /**
     * Constructs a {@code Tricycle} with full status and sidecar cover selection.
     *
     * @param plateNumber     the unique tricycle plate number
     * @param ownerName       the owner or driver name
     * @param slotNumber      the assigned parking slot identifier
     * @param hoursParked     the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param currentlyParked {@code true} if currently parked; {@code false} if checked out
     * @param hasSidecarCover {@code true} if the tricycle availed of a sidecar cover
     * @throws IllegalArgumentException if any base vehicle validation fails
     */
    public Tricycle(String plateNumber, String ownerName, String slotNumber,
                    double hoursParked, boolean currentlyParked, boolean hasSidecarCover) {
        super(plateNumber, ownerName, slotNumber, hoursParked, currentlyParked);
        this.hasSidecarCover = hasSidecarCover;
    }

    /**
     * Overloaded constructor for newly parked tricycles, defaulting
     * {@code currentlyParked} to {@code true}.
     *
     * @param plateNumber     the unique tricycle plate number
     * @param ownerName       the owner or driver name
     * @param slotNumber      the assigned parking slot identifier
     * @param hoursParked     the duration parked in hours ({@code > 0} and {@code <= 720})
     * @param hasSidecarCover {@code true} if the tricycle availed of a sidecar cover
     * @throws IllegalArgumentException if any base vehicle validation fails
     */
    public Tricycle(String plateNumber, String ownerName, String slotNumber,
                    double hoursParked, boolean hasSidecarCover) {
        this(plateNumber, ownerName, slotNumber, hoursParked, true, hasSidecarCover);
    }

    /**
     * Returns whether this tricycle has a sidecar cover add-on.
     *
     * @return {@code true} if sidecar cover is enabled; {@code false} otherwise
     */
    public boolean isHasSidecarCover() {
        return hasSidecarCover;
    }

    /**
     * Updates whether this tricycle uses a sidecar cover.
     *
     * @param hasSidecarCover {@code true} to include the flat sidecar cover fee
     */
    public void setHasSidecarCover(boolean hasSidecarCover) {
        this.hasSidecarCover = hasSidecarCover;
    }

    /**
     * Calculates the tricycle parking fee:
     * {@code hoursParked * 30.00 + (hasSidecarCover ? 15.00 : 0.0)}.
     *
     * @return the computed fee rounded to two decimal places
     */
    @Override
    public double calculateFee() {
        double fee = (getHoursParked() * HOURLY_RATE) + (hasSidecarCover ? SIDECAR_COVER_FEE : 0.0);
        return Math.round(fee * 100.0) / 100.0;
    }

    /**
     * Generates the tricycle-specific receipt summary with zero discount.
     *
     * @return the formatted receipt summary
     */
    @Override
    public String getReceiptSummary() {
        return getReceiptSummary(0.0);
    }

    /**
     * Generates the tricycle-specific receipt summary showing hourly rate and cover add-on.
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
     * Returns {@code "Tricycle"} as the vehicle type identifier.
     *
     * @return {@code "Tricycle"}
     */
    @Override
    public String getVehicleType() {
        return "Tricycle";
    }

    /**
     * Returns a display-friendly description of the sidecar cover option.
     *
     * @return formatted sidecar cover option description
     */
    @Override
    public String getExtraOptionDisplay() {
        return hasSidecarCover
                ? "Sidecar Cover: Yes (+" + CURRENCY_SYMBOL + "15.00)"
                : "Sidecar Cover: No";
    }

    /**
     * Returns the boolean string representation of {@code hasSidecarCover} for CSV storage.
     *
     * @return {@code "true"} or {@code "false"}
     */
    @Override
    public String getExtraOptionCsvValue() {
        return String.valueOf(hasSidecarCover);
    }
}
