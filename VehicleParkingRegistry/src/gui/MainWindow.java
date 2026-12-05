package gui;

import exceptions.VehicleNotFoundException;
import model.Vehicle;
import storage.ParkingStore;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Primary desktop application window for the Vehicle Parking Registry system.
 * Displays the searchable and sortable vehicle table, capacity and revenue KPI summary,
 * and action controls for parking, editing/checking out, deleting, exporting backups, and refreshing.
 */
public class MainWindow extends JFrame {

    private static final Color HEADER_BG = new Color(30, 41, 59);
    private static final Color SURFACE_BG = new Color(248, 250, 252);
    private static final Color CARD_BORDER = new Color(203, 213, 225);
    private static final Color PRIMARY_BTN = new Color(37, 99, 235);
    private static final Color SECONDARY_BTN = new Color(15, 118, 110);
    private static final Color DANGER_BTN = new Color(185, 28, 28);
    private static final Color NEUTRAL_BTN = new Color(71, 85, 105);
    private static final String CURRENCY_SYMBOL = "\u20B1";

    private static final String[] TABLE_COLUMNS = {
            "Plate Number", "Vehicle Type", "Owner Name", "Slot",
            "Hours Parked", "Status", "Extra Option", "Computed Fee"
    };

    private final ParkingStore parkingStore;

    private JTable vehicleTable;
    private DefaultTableModel vehicleTableModel;
    private JTextField searchField;
    private JComboBox<String> typeFilterComboBox;
    private JComboBox<String> statusFilterComboBox;
    private JButton clearFiltersButton;

    private JLabel occupiedSlotsValueLabel;
    private JLabel totalRecordsValueLabel;
    private JLabel totalRevenueValueLabel;
    private JLabel statusBarLabel;

    private JButton parkVehicleButton;
    private JButton editCheckoutButton;
    private JButton deleteSelectedButton;
    private JButton exportBackupButton;
    private JButton refreshButton;

    /**
     * Constructs the {@code MainWindow} backed by the given {@link ParkingStore}.
     *
     * @param parkingStore the parking storage implementation used for all data operations
     * @throws IllegalArgumentException if {@code parkingStore} is null
     */
    public MainWindow(ParkingStore parkingStore) {
        if (parkingStore == null) {
            throw new IllegalArgumentException("ParkingStore must not be null.");
        }
        this.parkingStore = parkingStore;
        initializeFrame();
        initializeComponents();
        refreshRegistryView();
    }

    private void initializeFrame() {
        setTitle("Vehicle Parking Registry - CS 214");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 660));
        setPreferredSize(new Dimension(1160, 720));
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(SURFACE_BG);
    }

    private void initializeComponents() {
        add(buildHeaderAndSummaryPanel(), BorderLayout.NORTH);
        add(buildCenterRegistryPanel(), BorderLayout.CENTER);
        add(buildActionAndStatusFooter(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeaderAndSummaryPanel() {
        JPanel northContainer = new JPanel(new BorderLayout());
        northContainer.setBackground(SURFACE_BG);

        JPanel bannerPanel = new JPanel(new BorderLayout());
        bannerPanel.setBackground(HEADER_BG);
        bannerPanel.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel("Vehicle Parking Registry");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Motorcycle, Tricycle & Car Parking Operations Dashboard");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(203, 213, 225));

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        titleStack.add(titleLabel);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(subtitleLabel);

        bannerPanel.add(titleStack, BorderLayout.WEST);

        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 14, 0));
        summaryRow.setBackground(SURFACE_BG);
        summaryRow.setBorder(new EmptyBorder(12, 16, 6, 16));

        occupiedSlotsValueLabel = new JLabel("0 / 30");
        totalRecordsValueLabel = new JLabel("0");
        totalRevenueValueLabel = new JLabel(CURRENCY_SYMBOL + "0.00");

        summaryRow.add(createSummaryCard("Occupied Slots (Active)", occupiedSlotsValueLabel, new Color(30, 64, 175)));
        summaryRow.add(createSummaryCard("Total Registered Vehicles", totalRecordsValueLabel, new Color(51, 65, 85)));
        summaryRow.add(createSummaryCard("Total Registry Revenue", totalRevenueValueLabel, new Color(21, 128, 61)));

        northContainer.add(bannerPanel, BorderLayout.NORTH);
        northContainer.add(summaryRow, BorderLayout.CENTER);
        return northContainer;
    }

    private JPanel createSummaryCard(String caption, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)));

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        captionLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        card.add(captionLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCenterRegistryPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(SURFACE_BG);
        centerPanel.setBorder(new EmptyBorder(6, 16, 10, 16));

        centerPanel.add(buildFilterToolbar(), BorderLayout.NORTH);
        centerPanel.add(buildVehicleTableScrollPane(), BorderLayout.CENTER);
        return centerPanel;
    }

    private JPanel buildFilterToolbar() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                new EmptyBorder(2, 8, 2, 8)));

        JLabel searchLabel = new JLabel("Search (Plate / Owner):");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        searchField = new JTextField(20);
        searchField.setToolTipText("Filter by plate number, owner name, or slot");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                populateTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                populateTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                populateTable();
            }
        });

        JLabel typeLabel = new JLabel("Vehicle Type:");
        typeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        typeFilterComboBox = new JComboBox<>(new String[]{"All Types", "Motorcycle", "Tricycle", "Car"});
        typeFilterComboBox.addActionListener(e -> populateTable());

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusFilterComboBox = new JComboBox<>(new String[]{"All Statuses", "Parked", "Checked Out"});
        statusFilterComboBox.addActionListener(e -> populateTable());

        clearFiltersButton = new JButton("Clear Filters");
        clearFiltersButton.addActionListener(e -> {
            searchField.setText("");
            typeFilterComboBox.setSelectedIndex(0);
            statusFilterComboBox.setSelectedIndex(0);
            populateTable();
        });

        filterPanel.add(searchLabel);
        filterPanel.add(searchField);
        filterPanel.add(typeLabel);
        filterPanel.add(typeFilterComboBox);
        filterPanel.add(statusLabel);
        filterPanel.add(statusFilterComboBox);
        filterPanel.add(clearFiltersButton);
        return filterPanel;
    }

    private JScrollPane buildVehicleTableScrollPane() {
        vehicleTableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4 || columnIndex == 7) {
                    return Double.class;
                }
                return String.class;
            }
        };

        vehicleTable = new JTable(vehicleTableModel);
        vehicleTable.setAutoCreateRowSorter(true);
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vehicleTable.setRowHeight(28);
        vehicleTable.setFillsViewportHeight(true);
        vehicleTable.getTableHeader().setReorderingAllowed(false);
        vehicleTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        vehicleTable.setFont(new Font("SansSerif", Font.PLAIN, 13));

        configureTableColumnRenderers();

        vehicleTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && vehicleTable.getSelectedRow() >= 0) {
                    handleEditCheckoutAction();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        return scrollPane;
    }

    private void configureTableColumnRenderers() {
        DefaultTableCellRenderer hoursRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                if (value instanceof Number number) {
                    setText(String.format(Locale.US, "%.2f hrs", number.doubleValue()));
                }
                return this;
            }
        };

        DefaultTableCellRenderer currencyRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(getFont().deriveFont(Font.BOLD));
                if (value instanceof Number number) {
                    setText(String.format(Locale.US, "%s%,.2f", CURRENCY_SYMBOL, number.doubleValue()));
                }
                return this;
            }
        };

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    if ("Parked".equals(value)) {
                        setForeground(new Color(21, 128, 61));
                    } else {
                        setForeground(new Color(100, 116, 139));
                    }
                }
                return this;
            }
        };

        vehicleTable.getColumnModel().getColumn(4).setCellRenderer(hoursRenderer);
        vehicleTable.getColumnModel().getColumn(5).setCellRenderer(statusRenderer);
        vehicleTable.getColumnModel().getColumn(7).setCellRenderer(currencyRenderer);

        vehicleTable.getColumnModel().getColumn(0).setPreferredWidth(105);
        vehicleTable.getColumnModel().getColumn(1).setPreferredWidth(95);
        vehicleTable.getColumnModel().getColumn(2).setPreferredWidth(175);
        vehicleTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        vehicleTable.getColumnModel().getColumn(4).setPreferredWidth(95);
        vehicleTable.getColumnModel().getColumn(5).setPreferredWidth(95);
        vehicleTable.getColumnModel().getColumn(6).setPreferredWidth(210);
        vehicleTable.getColumnModel().getColumn(7).setPreferredWidth(115);
    }

    private JPanel buildActionAndStatusFooter() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(SURFACE_BG);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonBar.setBackground(SURFACE_BG);
        buttonBar.setBorder(new EmptyBorder(0, 10, 4, 10));

        parkVehicleButton = createStyledButton("Park Vehicle", PRIMARY_BTN);
        editCheckoutButton = createStyledButton("Edit / Check-Out", SECONDARY_BTN);
        deleteSelectedButton = createStyledButton("Delete Selected", DANGER_BTN);
        exportBackupButton = createStyledButton("Export Backup CSV", NEUTRAL_BTN);
        refreshButton = createStyledButton("Refresh", NEUTRAL_BTN);

        parkVehicleButton.addActionListener(e -> handleParkVehicleAction());
        editCheckoutButton.addActionListener(e -> handleEditCheckoutAction());
        deleteSelectedButton.addActionListener(e -> handleDeleteSelectedAction());
        exportBackupButton.addActionListener(e -> handleExportBackupAction());
        refreshButton.addActionListener(e -> handleRefreshAction());

        buttonBar.add(parkVehicleButton);
        buttonBar.add(editCheckoutButton);
        buttonBar.add(deleteSelectedButton);
        buttonBar.add(exportBackupButton);
        buttonBar.add(refreshButton);

        statusBarLabel = new JLabel("Ready.");
        statusBarLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusBarLabel.setForeground(new Color(71, 85, 105));
        statusBarLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, CARD_BORDER),
                new EmptyBorder(6, 16, 6, 16)));

        footerPanel.add(buttonBar, BorderLayout.CENTER);
        footerPanel.add(statusBarLabel, BorderLayout.SOUTH);
        return footerPanel;
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.setOpaque(true);
        return button;
    }

    /**
     * Reloads the table rows and recalculates capacity and polymorphic revenue KPIs
     * from the current {@link ParkingStore} state.
     */
    public final void refreshRegistryView() {
        populateTable();
        updateSummaryMetrics();
    }

    /**
     * Displays a warning dialog if the most recent storage load encountered
     * damaged or malformed CSV lines that were safely skipped.
     */
    public void showLoadWarningsIfPresent() {
        List<String> warnings = parkingStore.getLastLoadWarnings();
        if (warnings.isEmpty()) {
            return;
        }
        StringBuilder message = new StringBuilder();
        message.append("The data file contained ").append(warnings.size())
                .append(" corrupted line(s) that were skipped during startup:\n\n");
        for (String warning : warnings) {
            message.append("- ").append(warning).append("\n");
        }
        JTextArea warningArea = new JTextArea(message.toString(), 10, 52);
        warningArea.setEditable(false);
        warningArea.setLineWrap(true);
        warningArea.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(warningArea),
                "Recovered from Corrupted CSV Lines",
                JOptionPane.WARNING_MESSAGE);
        statusBarLabel.setText("Loaded with " + warnings.size() + " skipped line warning(s).");
    }

    private void populateTable() {
        String query = searchField.getText();
        String typeFilter = (String) typeFilterComboBox.getSelectedItem();
        String statusFilter = (String) statusFilterComboBox.getSelectedItem();

        List<Vehicle> filtered = parkingStore.search(query, typeFilter);
        vehicleTableModel.setRowCount(0);

        int shownCount = 0;
        for (Vehicle vehicle : filtered) {
            if ("Parked".equals(statusFilter) && !vehicle.isCurrentlyParked()) {
                continue;
            }
            if ("Checked Out".equals(statusFilter) && vehicle.isCurrentlyParked()) {
                continue;
            }
            vehicleTableModel.addRow(new Object[]{
                    vehicle.getPlateNumber(),
                    vehicle.getVehicleType(),
                    vehicle.getOwnerName(),
                    vehicle.getSlotNumber(),
                    vehicle.getHoursParked(),
                    vehicle.getStatusDisplay(),
                    vehicle.getExtraOptionDisplay(),
                    vehicle.calculateFee()
            });
            shownCount++;
        }

        statusBarLabel.setText("Showing " + shownCount + " of " + parkingStore.findAll().size() + " vehicle record(s).");
    }

    private void updateSummaryMetrics() {
        List<Vehicle> allVehicles = parkingStore.findAll();
        int occupiedSlots = 0;
        double polymorphicTotalRevenue = 0.0;

        // Polymorphic dispatch: calculateFee() resolves at runtime for Motorcycle, Tricycle, and Car
        for (Vehicle vehicle : allVehicles) {
            if (vehicle.isCurrentlyParked()) {
                occupiedSlots++;
            }
            polymorphicTotalRevenue += vehicle.calculateFee();
        }

        int maxCapacity = parkingStore.getMaxCapacity();
        occupiedSlotsValueLabel.setText(occupiedSlots + " / " + maxCapacity);
        if (occupiedSlots >= maxCapacity) {
            occupiedSlotsValueLabel.setForeground(DANGER_BTN);
        } else {
            occupiedSlotsValueLabel.setForeground(new Color(30, 64, 175));
        }

        totalRecordsValueLabel.setText(String.valueOf(allVehicles.size()));
        totalRevenueValueLabel.setText(String.format(Locale.US, "%s%,.2f",
                CURRENCY_SYMBOL, polymorphicTotalRevenue));
    }

    private Vehicle getSelectedVehicle() {
        int viewRow = vehicleTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a vehicle record from the table first.",
                    "No Vehicle Selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = vehicleTable.convertRowIndexToModel(viewRow);
        String plateNumber = (String) vehicleTableModel.getValueAt(modelRow, 0);
        try {
            return parkingStore.findByPlate(plateNumber);
        } catch (VehicleNotFoundException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Vehicle Not Found",
                    JOptionPane.ERROR_MESSAGE);
            refreshRegistryView();
            return null;
        }
    }

    private void handleParkVehicleAction() {
        ParkVehicleDialog dialog = new ParkVehicleDialog(this, parkingStore);
        dialog.setVisible(true);
        if (dialog.isVehicleAdded()) {
            refreshRegistryView();
            statusBarLabel.setText("Registered new vehicle successfully.");
        }
    }

    private void handleEditCheckoutAction() {
        Vehicle selected = getSelectedVehicle();
        if (selected == null) {
            return;
        }
        EditCheckoutDialog dialog = new EditCheckoutDialog(this, parkingStore, selected);
        dialog.setVisible(true);
        if (dialog.isChangesSaved()) {
            refreshRegistryView();
            statusBarLabel.setText("Updated record for plate " + selected.getPlateNumber() + ".");
        }
    }

    private void handleDeleteSelectedAction() {
        Vehicle selected = getSelectedVehicle();
        if (selected == null) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete vehicle record for plate " + selected.getPlateNumber()
                        + " (" + selected.getOwnerName() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            parkingStore.delete(selected.getPlateNumber());
            parkingStore.save();
            refreshRegistryView();
            statusBarLabel.setText("Deleted plate " + selected.getPlateNumber() + ".");
        } catch (VehicleNotFoundException | IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete record: " + ex.getMessage(),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExportBackupAction() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Vehicle Parking Backup CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        fileChooser.setSelectedFile(new File("vehicles_backup.csv"));

        int choice = fileChooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File targetFile = fileChooser.getSelectedFile();
        if (!targetFile.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            targetFile = new File(targetFile.getParentFile(), targetFile.getName() + ".csv");
        }

        try {
            parkingStore.exportBackup(targetFile);
            JOptionPane.showMessageDialog(
                    this,
                    "Backup exported successfully to:\n" + targetFile.getAbsolutePath(),
                    "Backup Exported",
                    JOptionPane.INFORMATION_MESSAGE);
            statusBarLabel.setText("Exported backup CSV to " + targetFile.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to export backup CSV: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRefreshAction() {
        try {
            parkingStore.load();
            refreshRegistryView();
            showLoadWarningsIfPresent();
            statusBarLabel.setText("Reloaded registry data from storage.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to reload registry data: " + ex.getMessage(),
                    "Refresh Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
