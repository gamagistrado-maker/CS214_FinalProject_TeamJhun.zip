package storage;

import exceptions.DuplicatePlateNumberException;
import exceptions.ParkingFullException;
import exceptions.VehicleNotFoundException;
import model.Car;
import model.Motorcycle;
import model.Tricycle;
import model.Vehicle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * CSV-backed implementation of {@link ParkingStore} that persists vehicle records
 * to {@code data/vehicles.csv} using {@link BufferedReader} and {@link BufferedWriter}.
 * Provides damaged-line recovery during loading and enforces unique plate numbers
 * and maximum parking slot capacity.
 */
public class FileParkingStore implements ParkingStore {

    /** Default relative path to the CSV data file. */
    public static final String DEFAULT_DATA_PATH = "data" + File.separator + "vehicles.csv";

    private static final String CSV_HEADER =
            "type,plateNumber,ownerName,slotNumber,hoursParked,currentlyParked,extraOption";
    private static final int EXPECTED_COLUMN_COUNT = 7;

    private final File dataFile;
    private final int maxCapacity;
    private final List<Vehicle> vehicles;
    private final List<String> lastLoadWarnings;

    /**
     * Constructs a {@code FileParkingStore} using the default file path
     * ({@code data/vehicles.csv}) and default capacity ({@value ParkingStore#MAX_CAPACITY}).
     */
    public FileParkingStore() {
        this(new File(DEFAULT_DATA_PATH), MAX_CAPACITY);
    }

    /**
     * Constructs a {@code FileParkingStore} targeting a custom CSV file path
     * with the default capacity ({@value ParkingStore#MAX_CAPACITY}).
     *
     * @param filePath the path to the CSV persistence file
     * @throws IllegalArgumentException if {@code filePath} is null or blank
     */
    public FileParkingStore(String filePath) {
        this(validateFilePath(filePath), MAX_CAPACITY);
    }

    /**
     * Constructs a {@code FileParkingStore} with a specified data file and slot capacity.
     *
     * @param dataFile    the CSV file used for persistence
     * @param maxCapacity the maximum number of simultaneously parked vehicles (must be {@code >= 1})
     * @throws IllegalArgumentException if {@code dataFile} is null or {@code maxCapacity < 1}
     */
    public FileParkingStore(File dataFile, int maxCapacity) {
        if (dataFile == null) {
            throw new IllegalArgumentException("Data file must not be null.");
        }
        if (maxCapacity < 1) {
            throw new IllegalArgumentException("Maximum capacity must be at least 1.");
        }
        this.dataFile = dataFile;
        this.maxCapacity = maxCapacity;
        this.vehicles = new ArrayList<>();
        this.lastLoadWarnings = new ArrayList<>();
    }

    private static File validateFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        return new File(filePath.trim());
    }

    /**
     * Returns the backing CSV file used by this store.
     *
     * @return the primary CSV {@link File}
     */
    public File getDataFile() {
        return dataFile;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code vehicle} is null
     */
    @Override
    public void add(Vehicle vehicle) throws DuplicatePlateNumberException, ParkingFullException {
        Objects.requireNonNull(vehicle, "Vehicle must not be null.");
        if (indexOfPlate(vehicle.getPlateNumber()) >= 0) {
            throw new DuplicatePlateNumberException(vehicle.getPlateNumber());
        }
        if (vehicle.isCurrentlyParked() && getOccupiedSlotCount() >= maxCapacity) {
            throw new ParkingFullException(maxCapacity);
        }
        vehicles.add(vehicle);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code vehicle} is null
     */
    @Override
    public void update(Vehicle vehicle) throws VehicleNotFoundException, ParkingFullException {
        Objects.requireNonNull(vehicle, "Vehicle must not be null.");
        int index = indexOfPlate(vehicle.getPlateNumber());
        if (index < 0) {
            throw new VehicleNotFoundException(vehicle.getPlateNumber());
        }
        Vehicle existing = vehicles.get(index);
        if (!existing.isCurrentlyParked() && vehicle.isCurrentlyParked()
                && getOccupiedSlotCount() >= maxCapacity) {
            throw new ParkingFullException(maxCapacity);
        }
        vehicles.set(index, vehicle);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(String plateNumber) throws VehicleNotFoundException {
        int index = indexOfPlate(plateNumber);
        if (index < 0) {
            throw new VehicleNotFoundException(plateNumber);
        }
        vehicles.remove(index);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Vehicle findByPlate(String plateNumber) throws VehicleNotFoundException {
        int index = indexOfPlate(plateNumber);
        if (index < 0) {
            throw new VehicleNotFoundException(plateNumber);
        }
        return vehicles.get(index);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Vehicle> search(String query, String typeFilter) {
        String normalizedQuery = (query == null) ? "" : query.trim().toLowerCase(Locale.ROOT);
        String normalizedType = (typeFilter == null) ? "All" : typeFilter.trim();

        List<Vehicle> results = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            boolean matchesType = normalizedType.isEmpty()
                    || "All".equalsIgnoreCase(normalizedType)
                    || "All Types".equalsIgnoreCase(normalizedType)
                    || vehicle.getVehicleType().equalsIgnoreCase(normalizedType);
            if (!matchesType) {
                continue;
            }
            if (normalizedQuery.isEmpty()
                    || vehicle.getPlateNumber().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || vehicle.getOwnerName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || vehicle.getSlotNumber().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                results.add(vehicle);
            }
        }
        return results;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Vehicle> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(vehicles));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save() throws IOException {
        writeCsvFile(dataFile);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code destinationFile} is null
     */
    @Override
    public void exportBackup(File destinationFile) throws IOException {
        if (destinationFile == null) {
            throw new IllegalArgumentException("Backup destination file must not be null.");
        }
        writeCsvFile(destinationFile);
    }

    /**
     * Loads vehicle records from {@code dataFile}. Automatically creates parent directories
     * and initializes an empty CSV file if missing. Skips corrupted lines and records
     * detailed line-level warnings in {@link #getLastLoadWarnings()}.
     *
     * @throws IOException if the storage directory cannot be created or reading fails
     */
    @Override
    public void load() throws IOException {
        vehicles.clear();
        lastLoadWarnings.clear();

        ensureStorageReady();

        boolean loadCompleted = false;
        try {
            try (BufferedReader reader = new BufferedReader(new FileReader(dataFile, StandardCharsets.UTF_8))) {
                String line;
                int lineNumber = 0;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    if (lineNumber == 1 && isHeaderLine(trimmed)) {
                        continue;
                    }
                    try {
                        Vehicle parsed = parseCsvLine(trimmed);
                        if (indexOfPlate(parsed.getPlateNumber()) >= 0) {
                            throw new DuplicatePlateNumberException(parsed.getPlateNumber());
                        }
                        if (parsed.isCurrentlyParked() && getOccupiedSlotCount() >= maxCapacity) {
                            throw new ParkingFullException(maxCapacity);
                        }
                        vehicles.add(parsed);
                    } catch (Exception lineError) {
                        lastLoadWarnings.add(String.format(Locale.US,
                                "Line %d skipped: %s [Raw: %s]",
                                lineNumber, lineError.getMessage(), trimmed));
                    }
                }
            }
            loadCompleted = true;
        } catch (IOException ioEx) {
            throw new IOException("Unable to read vehicle registry file '"
                    + dataFile.getPath() + "': " + ioEx.getMessage(), ioEx);
        } finally {
            if (!loadCompleted) {
                lastLoadWarnings.add("Load aborted prematurely for file: " + dataFile.getPath());
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> getLastLoadWarnings() {
        return Collections.unmodifiableList(new ArrayList<>(lastLoadWarnings));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getOccupiedSlotCount() {
        int occupied = 0;
        for (Vehicle vehicle : vehicles) {
            if (vehicle.isCurrentlyParked()) {
                occupied++;
            }
        }
        return occupied;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double calculateTotalRevenue() {
        double total = 0.0;
        for (Vehicle vehicle : vehicles) {
            total += vehicle.calculateFee();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double calculateActiveParkedRevenue() {
        double total = 0.0;
        for (Vehicle vehicle : vehicles) {
            if (vehicle.isCurrentlyParked()) {
                total += vehicle.calculateFee();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    private void ensureStorageReady() throws IOException {
        File parentDir = dataFile.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IOException("Failed to create storage directory: " + parentDir.getPath());
        }
        if (!dataFile.exists()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile, StandardCharsets.UTF_8))) {
                writer.write(CSV_HEADER);
                writer.newLine();
            }
        }
    }

    private void writeCsvFile(File targetFile) throws IOException {
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IOException("Failed to create output directory: " + parentDir.getPath());
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Vehicle vehicle : vehicles) {
                writer.write(vehicle.toCsvRow());
                writer.newLine();
            }
        }
    }

    private int indexOfPlate(String plateNumber) {
        if (plateNumber == null) {
            return -1;
        }
        String normalized = plateNumber.trim().toUpperCase(Locale.ROOT);
        for (int i = 0; i < vehicles.size(); i++) {
            if (vehicles.get(i).getPlateNumber().equalsIgnoreCase(normalized)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isHeaderLine(String trimmedLine) {
        return trimmedLine.toLowerCase(Locale.ROOT).startsWith("type,platenumber,");
    }

    private static Vehicle parseCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != EXPECTED_COLUMN_COUNT) {
            throw new IllegalArgumentException(
                    "Expected " + EXPECTED_COLUMN_COUNT + " columns but found " + parts.length + ".");
        }

        String type = parts[0].trim();
        String plate = parts[1].trim();
        String owner = parts[2].trim();
        String slot = parts[3].trim();
        double hours = parsePositiveDouble(parts[4].trim());
        boolean parked = parseStrictBoolean(parts[5].trim(), "currentlyParked");
        String extra = parts[6].trim();

        if ("Motorcycle".equalsIgnoreCase(type)) {
            boolean hasLocker = parseStrictBoolean(extra, "hasHelmetLocker");
            return new Motorcycle(plate, owner, slot, hours, parked, hasLocker);
        }
        if ("Tricycle".equalsIgnoreCase(type)) {
            boolean hasCover = parseStrictBoolean(extra, "hasSidecarCover");
            return new Tricycle(plate, owner, slot, hours, parked, hasCover);
        }
        if ("Car".equalsIgnoreCase(type)) {
            return new Car(plate, owner, slot, hours, parked, extra);
        }
        throw new IllegalArgumentException("Unknown vehicle type '" + type + "'.");
    }

    private static double parsePositiveDouble(String raw) {
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid numeric hours value '" + raw + "'.");
        }
    }

    private static boolean parseStrictBoolean(String raw, String fieldName) {
        if ("true".equalsIgnoreCase(raw)) {
            return true;
        }
        if ("false".equalsIgnoreCase(raw)) {
            return false;
        }
        throw new IllegalArgumentException("Invalid boolean for " + fieldName + ": '" + raw + "'.");
    }
}
