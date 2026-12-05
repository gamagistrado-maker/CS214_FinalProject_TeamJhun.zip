package exceptions;

/**
 * Checked exception thrown when attempting to register a vehicle whose
 * plate number already exists in the parking registry.
 */
public class DuplicatePlateNumberException extends Exception {

    private final String plateNumber;

    /**
     * Constructs a {@code DuplicatePlateNumberException} with a default descriptive message.
     *
     * @param plateNumber the duplicate plate number that caused the conflict
     */
    public DuplicatePlateNumberException(String plateNumber) {
        this(plateNumber, "A vehicle with plate number '" + plateNumber + "' is already registered.");
    }

    /**
     * Constructs a {@code DuplicatePlateNumberException} with a custom detail message.
     *
     * @param plateNumber the duplicate plate number that caused the conflict
     * @param message     the detailed error message
     */
    public DuplicatePlateNumberException(String plateNumber, String message) {
        super(message);
        this.plateNumber = plateNumber;
    }

    /**
     * Returns the duplicate plate number associated with this exception.
     *
     * @return the duplicate plate number
     */
    public String getPlateNumber() {
        return plateNumber;
    }
}
