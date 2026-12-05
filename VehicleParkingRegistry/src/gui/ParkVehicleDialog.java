package gui;

import exceptions.DuplicatePlateNumberException;
import exceptions.ParkingFullException;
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
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.Locale;

/**
 * Modal dialog for registering and parking a new {@link Motorcycle}, {@link Tricycle},
 * or {@link Car} in the facility. Dynamically switches the subclass-specific option
 * control based on the selected vehicle type and validates all input before saving.
 */
public class ParkVehicleDialog extends JDialog {

    private static final String CARD_MOTORCYCLE = "Motorcycle";
    private static final String CARD_TRICYCLE = "Tricycle";
    private static final String CARD_CAR = "Car";
    private static final String CURRENCY_SYMBOL = "\u20B1";

    private final ParkingStore parkingStore;
    private boolean vehicleAdded;

    private JComboBox<String> vehicleTypeComboBox;
    private JTextField plateNumberField;
    private JTextField ownerNameField;
    private JTextField slotNumberField;
    private JTextField hoursParkedField;

    private JPanel dynamicOptionPanel;
    private CardLayout dynamicOptionLayout;
    private JCheckBox helmetLockerCheckBox;
    private JCheckBox sidecarCoverCheckBox;
    private JComboBox<String> vehicleSizeComboBox;

    private JLabel estimatedFeeLabel;
    private JButton parkSaveButton;
    private JButton cancelButton;

    /**
     * Constructs a modal {@code ParkVehicleDialog}.
     *
     * @param owner        the parent window frame
     * @param parkingStore the parking store used to register and persist the new vehicle
     */
    public ParkVehicleDialog(JFrame owner, ParkingStore parkingStore) {
        super(owner, "Park New Vehicle", true);
        if (parkingStore == null) {
            throw new IllegalArgumentException("ParkingStore must not be null.");
        }
        this.parkingStore = parkingStore;
        this.vehicleAdded = false;
        initializeDialog();
    }

    /**
     * Indicates whether a vehicle was successfully added and saved before closing.
     *
     * @return {@code true} if a vehicle was added; {@code false} otherwise
     */
    public boolean isVehicleAdded() {
        return vehicleAdded;
    }

    private void initializeDialog() {
        setLayout(new BorderLayout(0, 10));
        setResizable(false);
        getContentPane().setBackground(new Color(248, 250, 252));

        add(buildFormPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        updateDynamicOptionPanel();
        updateFeeEstimatePreview();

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

        vehicleTypeComboBox = new JComboBox<>(new String[]{CARD_MOTORCYCLE, CARD_TRICYCLE, CARD_CAR});
        plateNumberField = new JTextField(18);
        ownerNameField = new JTextField(18);
        slotNumberField = new JTextField(18);
        hoursParkedField = new JTextField("1.0", 18);

        addFormRow(formPanel, gbc, 0, "Vehicle Type:", vehicleTypeComboBox);
        addFormRow(formPanel, gbc, 1, "Plate Number:", plateNumberField);
        addFormRow(formPanel, gbc, 2, "Owner Name:", ownerNameField);
        addFormRow(formPanel, gbc, 3, "Slot Number:", slotNumberField);
        addFormRow(formPanel, gbc, 4, "Hours Parked:", hoursParkedField);

        dynamicOptionLayout = new CardLayout();
        dynamicOptionPanel = new JPanel(dynamicOptionLayout);
        dynamicOptionPanel.setOpaque(false);

        helmetLockerCheckBox = new JCheckBox("Include Helmet Locker");
        helmetLockerCheckBox.setOpaque(false);
        sidecarCoverCheckBox = new JCheckBox("Include Sidecar Cover");
        sidecarCoverCheckBox.setOpaque(false);
        vehicleSizeComboBox = new JComboBox<>(new String[]{Car.SIZE_SEDAN, Car.SIZE_SUV});

        JPanel motoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        motoPanel.setOpaque(false);
        motoPanel.add(helmetLockerCheckBox);

        JPanel trikePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        trikePanel.setOpaque(false);
        trikePanel.add(sidecarCoverCheckBox);

        JPanel carPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        carPanel.setOpaque(false);
        carPanel.add(vehicleSizeComboBox);

        dynamicOptionPanel.add(motoPanel, CARD_MOTORCYCLE);
        dynamicOptionPanel.add(trikePanel, CARD_TRICYCLE);
        dynamicOptionPanel.add(carPanel, CARD_CAR);

        addFormRow(formPanel, gbc, 5, "Vehicle Option:", dynamicOptionPanel);

        estimatedFeeLabel = new JLabel(CURRENCY_SYMBOL + "0.00");
        estimatedFeeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        estimatedFeeLabel.setForeground(new Color(21, 128, 61));
        addFormRow(formPanel, gbc, 6, "Estimated Fee:", estimatedFeeLabel);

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
        vehicleTypeComboBox.addActionListener(e -> {
            updateDynamicOptionPanel();
            updateFeeEstimatePreview();
        });
        helmetLockerCheckBox.addActionListener(e -> updateFeeEstimatePreview());
        sidecarCoverCheckBox.addActionListener(e -> updateFeeEstimatePreview());
        vehicleSizeComboBox.addActionListener(e -> updateFeeEstimatePreview());

        hoursParkedField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateFeeEstimatePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateFeeEstimatePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateFeeEstimatePreview();
            }
        });
    }

    private JPanel buildButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 12, 6, 12));
        buttonPanel.setOpaque(false);

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        parkSaveButton = new JButton("Park Vehicle");
        parkSaveButton.setBackground(new Color(37, 99, 235));
        parkSaveButton.setForeground(Color.WHITE);
        parkSaveButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        parkSaveButton.setOpaque(true);
        parkSaveButton.addActionListener(e -> handleParkSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(parkSaveButton);
        getRootPane().setDefaultButton(parkSaveButton);
        return buttonPanel;
    }

    private void updateDynamicOptionPanel() {
        String selectedType = (String) vehicleTypeComboBox.getSelectedItem();
        if (selectedType != null) {
            dynamicOptionLayout.show(dynamicOptionPanel, selectedType);
        }
    }

    private void updateFeeEstimatePreview() {
        try {
            double hours = Double.parseDouble(hoursParkedField.getText().trim());
            Vehicle preview = buildVehicleInstance("TMP-001", "Preview Owner", "A-01", hours);
            estimatedFeeLabel.setText(String.format(Locale.US, "%s%.2f", CURRENCY_SYMBOL, preview.calculateFee()));
            estimatedFeeLabel.setForeground(new Color(21, 128, 61));
        } catch (IllegalArgumentException ex) {
            estimatedFeeLabel.setText("Enter valid hours (> 0 and <= 720)");
            estimatedFeeLabel.setForeground(new Color(185, 28, 28));
        }
    }

    private Vehicle buildVehicleInstance(String plate, String owner, String slot, double hours) {
        String selectedType = (String) vehicleTypeComboBox.getSelectedItem();
        if (CARD_MOTORCYCLE.equals(selectedType)) {
            return new Motorcycle(plate, owner, slot, hours, helmetLockerCheckBox.isSelected());
        }
        if (CARD_TRICYCLE.equals(selectedType)) {
            return new Tricycle(plate, owner, slot, hours, sidecarCoverCheckBox.isSelected());
        }
        String carSize = (String) vehicleSizeComboBox.getSelectedItem();
        return new Car(plate, owner, slot, hours, carSize);
    }

    private void handleParkSave() {
        parkSaveButton.setEnabled(false);
        try {
            String plate = plateNumberField.getText().trim();
            String owner = ownerNameField.getText().trim();
            String slot = slotNumberField.getText().trim();
            String rawHours = hoursParkedField.getText().trim();

            if (plate.isEmpty() || owner.isEmpty() || slot.isEmpty() || rawHours.isEmpty()) {
                throw new IllegalArgumentException("All fields are required. Please complete every input.");
            }

            double hours;
            try {
                hours = Double.parseDouble(rawHours);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Hours parked must be a valid decimal or whole number.");
            }

            Vehicle newVehicle = buildVehicleInstance(plate, owner, slot, hours);
            parkingStore.add(newVehicle);
            parkingStore.save();
            vehicleAdded = true;
            dispose();
        } catch (DuplicatePlateNumberException | ParkingFullException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Unable to Park Vehicle",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save vehicle record to storage: " + ex.getMessage(),
                    "Storage Save Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            parkSaveButton.setEnabled(true);
        }
    }
}
