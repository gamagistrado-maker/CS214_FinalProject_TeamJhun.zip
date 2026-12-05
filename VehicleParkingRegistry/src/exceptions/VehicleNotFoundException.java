package exceptions;

/**
 * Checked exception thrown when a requested vehicle record cannot be found
 * in the parking registry by its plate number.
 */
public class VehicleNotFoundException extends Exception {

    private final String plateNumber;

    /**
     * Constructs a {@code VehicleNotFoundException} with a default descriptive message.
     *
     * @param plateNumber the plate number that could not be located
     */
    public VehicleNotFoundException(String plateNumber) {
        this(plateNumber, "No vehicle found with plate number '" + plateNumber + "'.");
    }

    /**
     * Constructs a {@code VehicleNotFoundException} with a custom detail message.
     *
     * @param plateNumber the plate number that could not be located
     * @param message     the detailed error message
     */
    public VehicleNotFoundException(String plateNumber, String message) {
        super(message);
        this.plateNumber = plateNumber;
    }

    /**
     * Returns the plate number that was not found.
     *
     * @return the missing plate number
     */
    public String getPlateNumber() {
        return plateNumber;
    }
}
