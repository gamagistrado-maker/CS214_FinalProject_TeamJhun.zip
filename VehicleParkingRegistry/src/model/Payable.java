package model;

/**
 * Defines the contract for objects that can calculate a parking fee
 * and produce a formatted payment receipt summary.
 */
public interface Payable {

    /**
     * Calculates the total base parking fee before any discounts.
     *
     * @return the computed parking fee in Philippine Pesos
     */
    double calculateFee();

    /**
     * Generates a formatted receipt summary describing the fee breakdown
     * and vehicle parking details.
     *
     * @return a multi-line human-readable receipt summary
     */
    String getReceiptSummary();
}
