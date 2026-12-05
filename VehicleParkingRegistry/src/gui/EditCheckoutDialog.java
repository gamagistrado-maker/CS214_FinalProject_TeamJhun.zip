package gui;

import exceptions.ParkingFullException;
import exceptions.VehicleNotFoundException;
import model.Car;
import model.Motorcycle;
import model.Tricycle;
import model.Vehicle;
import storage.ParkingStore;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.Locale;

/**
 * Modal dialog for editing an existing {@link Vehicle} record, previewing discounted
 * fees via {@link Vehicle#calculateFee(double)}, displaying formatted receipts via
 * {@link Vehicle#getReceiptSummary(double)}, and checking out parked vehicles.
 */
public class EditCheckoutDialog extends JDialog {

    private static final String CURRENCY_SYMBOL = "\u20B1";

    private final ParkingStore parkingStore;
    private final Vehicle targetVehicle;
    private boolean changesSaved;

    private JLabel plateNumberValueLabel;
    private JLabel vehicleTypeValueLabel;
    private JTextField ownerNameField;
    private JTextField slotNumberField;
    private JTextField hoursParkedField;
    private JCheckBox currentlyParkedCheckBox;

    private JCheckBox helmetLockerCheckBox;
    private JCheckBox sidecarCoverCheckBox;
    private JComboBox<String> vehicleSizeComboBox;

    private JTextField discountPercentField;
    private JLabel baseFeeValueLabel;
    private JLabel discountedFeeValueLabel;

    private JButton previewReceiptButton;
    private JButton saveChangesButton;
    private JButton checkoutVehicleButton;
    private JButton cancelButton;

    /**
     * Constructs a modal {@code EditCheckoutDialog} for the given vehicle record.
     *
     * @param owner         the parent window frame
     * @param parkingStore  the storage layer used to persist updates
     * @param targetVehicle the vehicle record being edited or checked out
     */
    public EditCheckoutDialog(JFrame owner, ParkingStore parkingStore, Vehicle targetVehicle) {
        super(owner, "Edit / Check-Out Vehicle - " + targetVehicle.getPlateNumber(), true);
        if (parkingStore == null || targetVehicle == null) {
            throw new IllegalArgumentException("ParkingStore and target Vehicle must not be null.");
        }
        this.parkingStore = parkingStore;
        this.targetVehicle = targetVehicle;
        this.changesSaved = false;
        initializeDialog();
    }

    /**
     * Indicates whether updates or checkout changes were saved before closing.
     *
     * @return {@code true} if changes were saved; {@code false} otherwise
     */
    public boolean isChangesSaved() {
        return changesSaved;
    }

    private void initializeDialog() {
        setLayout(new BorderLayout(0, 10));
        setResizable(false);
        getContentPane().setBackground(new Color(248, 250, 252));

        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        updateFeePreview();

        pack();
        setLocationRelativeTo(getOwner());
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(14, 16, 6, 16),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(203, 213, 225)),
                        new EmptyBorder(14, 16, 14, 16))));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        plateNumberValueLabel = new JLabel(targetVehicle.getPlateNumber());
        plateNumberValueLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        vehicleTypeValueLabel = new JLabel(targetVehicle.getVehicleType());
        vehicleTypeValueLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        ownerNameField = new JTextField(targetVehicle.getOwnerName(), 20);
        slotNumberField = new JTextField(targetVehicle.getSlotNumber(), 20);
        hoursParkedField = new JTextField(String.format(Locale.US, "%.2f", targetVehicle.getHoursParked()), 20);
        currentlyParkedCheckBox = new JCheckBox("Currently Parked (Occupying Slot)", targetVehicle.isCurrentlyParked());
        currentlyParkedCheckBox.setOpaque(false);

        addFormRow(formPanel, gbc, 0, "Plate Number:", plateNumberValueLabel);
        addFormRow(formPanel, gbc, 1, "Vehicle Type:", vehicleTypeValueLabel);
        addFormRow(formPanel, gbc, 2, "Owner Name:", ownerNameField);
        addFormRow(formPanel, gbc, 3, "Slot Number:", slotNumberField);
        addFormRow(formPanel, gbc, 4, "Hours Parked:", hoursParkedField);
        addFormRow(formPanel, gbc, 5, "Parking Status:", currentlyParkedCheckBox);

        int nextRow = 6;
        if (targetVehicle instanceof Motorcycle motorcycle) {
            helmetLockerCheckBox = new JCheckBox("Include Helmet Locker", motorcycle.isHasHelmetLocker());
            helmetLockerCheckBox.setOpaque(false);
            helmetLockerCheckBox.addActionListener(e -> updateFeePreview());
            addFormRow(formPanel, gbc, nextRow++, "Motorcycle Option:", helmetLockerCheckBox);
        } else if (targetVehicle instanceof Tricycle tricycle) {
            sidecarCoverCheckBox = new JCheckBox("Include Sidecar Cover", tricycle.isHasSidecarCover());
            sidecarCoverCheckBox.setOpaque(false);
            sidecarCoverCheckBox.addActionListener(e -> updateFeePreview());
            addFormRow(formPanel, gbc, nextRow++, "Tricycle Option:", sidecarCoverCheckBox);
        } else if (targetVehicle instanceof Car car) {
            vehicleSizeComboBox = new JComboBox<>(new String[]{Car.SIZE_SEDAN, Car.SIZE_SUV});
            vehicleSizeComboBox.setSelectedItem(car.getVehicleSize());
            vehicleSizeComboBox.addActionListener(e -> updateFeePreview());
            addFormRow(formPanel, gbc, nextRow++, "Car Size Tier:", vehicleSizeComboBox);
        }

        discountPercentField = new JTextField("0", 20);
        discountPercentField.setToolTipText("Enter discount percentage from 0 to 50");
        addFormRow(formPanel, gbc, nextRow++, "Discount (% [0-50]):", discountPercentField);

        baseFeeValueLabel = new JLabel(CURRENCY_SYMBOL + "0.00");
        baseFeeValueLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        addFormRow(formPanel, gbc, nextRow++, "Base Fee:", baseFeeValueLabel);

        discountedFeeValueLabel = new JLabel(CURRENCY_SYMBOL + "0.00");
        discountedFeeValueLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        discountedFeeValueLabel.setForeground(new Color(21, 128, 61));
        addFormRow(formPanel, gbc, nextRow, "Total Due (After Discount):", discountedFeeValueLabel);

        attachPreviewListeners();
        return formPanel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int rowIndex, String labelText, java.awt.Component input) {
        gbc.gridx = 0;
        gbc.gridy = rowIndex;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(input, gbc);
    }

    private void attachPreviewListeners() {
        DocumentListener previewListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateFeePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateFeePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateFeePreview();
            }
        };
        hoursParkedField.getDocument().addDocumentListener(previewListener);
        discountPercentField.getDocument().addDocumentListener(previewListener);
        currentlyParkedCheckBox.addActionListener(e -> updateFeePreview());
    }

    private JPanel buildButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 12, 6, 12));
        buttonPanel.setOpaque(false);

        previewReceiptButton = new JButton("Preview Receipt");
        previewReceiptButton.addActionListener(e -> handlePreviewReceipt());

        saveChangesButton = new JButton("Save Changes");
        saveChangesButton.setBackground(new Color(37, 99, 235));
        saveChangesButton.setForeground(Color.WHITE);
        saveChangesButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        saveChangesButton.setOpaque(true);
        saveChangesButton.addActionListener(e -> handleSave(false));

        checkoutVehicleButton = new JButton("Check Out & Receipt");
        checkoutVehicleButton.setBackground(new Color(15, 118, 110));
        checkoutVehicleButton.setForeground(Color.WHITE);
        checkoutVehicleButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        checkoutVehicleButton.setOpaque(true);
        checkoutVehicleButton.addActionListener(e -> handleSave(true));

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(previewReceiptButton);
        buttonPanel.add(saveChangesButton);
        buttonPanel.add(checkoutVehicleButton);
        buttonPanel.add(cancelButton);
        return buttonPanel;
    }

    private double parseDiscountRate() {
        String rawDiscount = discountPercentField.getText().trim();
        if (rawDiscount.isEmpty()) {
            throw new IllegalArgumentException("Discount percentage must not be blank (enter 0 to 50).");
        }
        double percent;
        try {
            percent = Double.parseDouble(rawDiscount);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Discount percentage must be a valid number between 0 and 50.");
        }
        return percent / 100.0;
    }

    private Vehicle buildCandidateVehicle(boolean forceCheckedOut) {
        String owner = ownerNameField.getText().trim();
        String slot = slotNumberField.getText().trim();
        String rawHours = hoursParkedField.getText().trim();
        if (owner.isEmpty() || slot.isEmpty() || rawHours.isEmpty()) {
            throw new IllegalArgumentException("Owner name, slot number, and hours parked must not be blank.");
        }
        double hours;
        try {
            hours = Double.parseDouble(rawHours);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Hours parked must be a valid number.");
        }

        boolean parkedStatus = !forceCheckedOut && currentlyParkedCheckBox.isSelected();
        String plate = targetVehicle.getPlateNumber();

        if (targetVehicle instanceof Motorcycle) {
            return new Motorcycle(plate, owner, slot, hours, parkedStatus, helmetLockerCheckBox.isSelected());
        }
        if (targetVehicle instanceof Tricycle) {
            return new Tricycle(plate, owner, slot, hours, parkedStatus, sidecarCoverCheckBox.isSelected());
        }
        String carSize = (String) vehicleSizeComboBox.getSelectedItem();
        return new Car(plate, owner, slot, hours, parkedStatus, carSize);
    }

    private void updateFeePreview() {
        try {
            double hours = Double.parseDouble(hoursParkedField.getText().trim());
            Vehicle previewVehicle;
            if (targetVehicle instanceof Motorcycle) {
                previewVehicle = new Motorcycle("TMP-001", "Preview", "A-01",
                        hours, true, helmetLockerCheckBox.isSelected());
            } else if (targetVehicle instanceof Tricycle) {
                previewVehicle = new Tricycle("TMP-001", "Preview", "A-01",
                        hours, true, sidecarCoverCheckBox.isSelected());
            } else {
                previewVehicle = new Car("TMP-001", "Preview", "A-01",
                        hours, true, (String) vehicleSizeComboBox.getSelectedItem());
            }

            double discountRate = parseDiscountRate();
            double baseFee = previewVehicle.calculateFee();
            double discountedFee = previewVehicle.calculateFee(discountRate);

            baseFeeValueLabel.setText(String.format(Locale.US, "%s%.2f", CURRENCY_SYMBOL, baseFee));
            discountedFeeValueLabel.setText(String.format(Locale.US, "%s%.2f", CURRENCY_SYMBOL, discountedFee));
            discountedFeeValueLabel.setForeground(new Color(21, 128, 61));
        } catch (IllegalArgumentException ex) {
            baseFeeValueLabel.setText("--");
            discountedFeeValueLabel.setText("Invalid hours or discount (0-50%)");
            discountedFeeValueLabel.setForeground(new Color(185, 28, 28));
        }
    }

    private void handlePreviewReceipt() {
        try {
            Vehicle preview = buildCandidateVehicle(false);
            double discountRate = parseDiscountRate();
            String receipt = preview.getReceiptSummary(discountRate);
            showReceiptDialog("Receipt Preview", receipt);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSave(boolean checkOutVehicle) {
        saveChangesButton.setEnabled(false);
        checkoutVehicleButton.setEnabled(false);
        try {
            Vehicle updatedVehicle = buildCandidateVehicle(checkOutVehicle);
            double discountRate = parseDiscountRate();
            updatedVehicle.calculateFee(discountRate);

            parkingStore.update(updatedVehicle);
            parkingStore.save();
            changesSaved = true;

            if (checkOutVehicle) {
                showReceiptDialog("Vehicle Checked Out - Official Receipt",
                        updatedVehicle.getReceiptSummary(discountRate));
            }
            dispose();
        } catch (VehicleNotFoundException | ParkingFullException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validation / Update Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save updated vehicle record: " + ex.getMessage(),
                    "Storage Save Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            saveChangesButton.setEnabled(true);
            checkoutVehicleButton.setEnabled(true);
        }
    }

    private void showReceiptDialog(String title, String receiptText) {
        JTextArea receiptArea = new JTextArea(receiptText, 16, 42);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setMargin(new Insets(8, 10, 8, 10));
        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(receiptArea),
                title,
                JOptionPane.INFORMATION_MESSAGE);
    }
}
