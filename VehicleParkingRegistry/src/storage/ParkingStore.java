package storage;

import exceptions.DuplicatePlateNumberException;
import exceptions.ParkingFullException;
import exceptions.VehicleNotFoundException;
import model.Vehicle;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Defines the storage and query contract for managing parked and checked-out
 * {@link Vehicle} records in the parking registry.
 */
public interface ParkingStore {

    /** Default maximum active slot capacity of the parking facility. */
    int MAX_CAPACITY = 30;

    /**
     * Adds a new vehicle record to the registry.
     *
     * @param vehicle the vehicle to register
     * @throws DuplicatePlateNumberException if a vehicle with the same plate number already exists
     * @throws ParkingFullException          if the vehicle is actively parked and occupied slots have reached capacity
     */
    void add(Vehicle vehicle) throws DuplicatePlateNumberException, ParkingFullException;

    /**
     * Updates an existing vehicle record matched by plate number.
     *
     * @param vehicle the updated vehicle object
     * @throws VehicleNotFoundException if no record matches the vehicle's plate number
     * @throws ParkingFullException     if reactivating a checked-out vehicle exceeds active capacity
     */
    void update(Vehicle vehicle) throws VehicleNotFoundException, ParkingFullException;

    /**
     * Deletes a vehicle record from the registry by plate number.
     *
     * @param plateNumber the plate number of the record to remove
     * @throws VehicleNotFoundException if no record matches {@code plateNumber}
     */
    void delete(String plateNumber) throws VehicleNotFoundException;

    /**
     * Finds a vehicle record by its unique plate number (case-insensitive).
     *
     * @param plateNumber the plate number to search for
     * @return the matching {@link Vehicle}
     * @throws VehicleNotFoundException if no matching record exists
     */
    Vehicle findByPlate(String plateNumber) throws VehicleNotFoundException;

    /**
     * Searches vehicle records by plate number or owner name and filters by vehicle type.
     *
     * @param query      optional substring matching plate number or owner name (blank returns all)
     * @param typeFilter optional type name ({@code "Motorcycle"}, {@code "Tricycle"}, {@code "Car"},
     *                   or {@code "All"} / null for no type restriction)
     * @return an unmodifiable or defensive list of matching vehicles
     */
    List<Vehicle> search(String query, String typeFilter);

    /**
     * Returns all vehicle records currently held in the registry.
     *
     * @return a defensive list of all registered vehicles
     */
    List<Vehicle> findAll();

    /**
     * Persists all in-memory vehicle records to the primary storage medium.
     *
     * @throws IOException if writing to storage fails
     */
    void save() throws IOException;

    /**
     * Loads vehicle records from the primary storage medium, skipping damaged lines
     * and recording warnings accessible via {@link #getLastLoadWarnings()}.
     *
     * @throws IOException if reading from storage fails due to I/O errors
     */
    void load() throws IOException;

    /**
     * Exports a backup CSV snapshot of all records to the specified file.
     *
     * @param destinationFile the target backup file to write
     * @throws IOException if writing the backup file fails
     */
    void exportBackup(File destinationFile) throws IOException;

    /**
     * Returns warning messages generated during the most recent {@link #load()} call
     * for any skipped or corrupted lines.
     *
     * @return a defensive list of warning messages
     */
    List<String> getLastLoadWarnings();

    /**
     * Counts the number of vehicles currently occupying an active parking slot.
     *
     * @return count of vehicles where {@code isCurrentlyParked()} is {@code true}
     */
    int getOccupiedSlotCount();

    /**
     * Returns the configured maximum active parking slot capacity.
     *
     * @return maximum active parking slots
     */
    int getMaxCapacity();

    /**
     * Computes total revenue across all registered vehicles using polymorphic dispatch.
     *
     * @return sum of {@link Vehicle#calculateFee()} across all records
     */
    double calculateTotalRevenue();

    /**
     * Computes total revenue for currently parked vehicles only using polymorphic dispatch.
     *
     * @return sum of {@link Vehicle#calculateFee()} across active parked records
     */
    double calculateActiveParkedRevenue();
}
