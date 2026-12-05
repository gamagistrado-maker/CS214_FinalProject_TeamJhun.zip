import gui.MainWindow;
import storage.FileParkingStore;
import storage.ParkingStore;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;

/**
 * Application entry point for the Vehicle Parking Registry desktop application.
 * Configures the Swing Look and Feel, initializes the CSV-backed {@link ParkingStore},
 * loads persisted records, and launches {@link MainWindow} on the Event Dispatch Thread.
 */
public class Main {

    /**
     * Prevents unnecessary instantiation of the entry-point utility class.
     */
    private Main() {
    }

    /**
     * Launches the Vehicle Parking Registry GUI application.
     *
     * @param args optional command-line arguments (unused)
     */
    public static void main(String[] args) {
        configureLookAndFeel();

        ParkingStore store = new FileParkingStore(FileParkingStore.DEFAULT_DATA_PATH);
        try {
            store.load();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Unable to initialize parking data file: " + ex.getMessage(),
                    "Startup Storage Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(store);
            window.setVisible(true);
            window.showLoadWarningsIfPresent();
        });
    }

    private static void configureLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back cleanly to the default cross-platform Look and Feel
        }
    }
}
