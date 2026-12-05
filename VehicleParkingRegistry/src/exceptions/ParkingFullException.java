package exceptions;

/**
 * Checked exception thrown when attempting to park a vehicle while the
 * parking facility has already reached its maximum active slot capacity.
 */
public class ParkingFullException extends Exception {

    private final int maxCapacity;

    /**
     * Constructs a {@code ParkingFullException} with a default descriptive message.
     *
     * @param maxCapacity the maximum number of active parking slots allowed
     */
    public ParkingFullException(int maxCapacity) {
        this(maxCapacity, "Parking lot is at full capacity (" + maxCapacity + " / " + maxCapacity + " slots occupied).");
    }

    /**
     * Constructs a {@code ParkingFullException} with a custom detail message.
     *
     * @param maxCapacity the maximum number of active parking slots allowed
     * @param message     the detailed error message
     */
    public ParkingFullException(int maxCapacity, String message) {
        super(message);
        this.maxCapacity = maxCapacity;
    }

    /**
     * Returns the maximum parking capacity associated with this exception.
     *
     * @return the maximum active slot capacity
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }
}
