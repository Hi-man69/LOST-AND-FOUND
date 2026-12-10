import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set System Look & Feel to make native elements blend cleanly
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Default swing UI fallback if system Look & Feel is unavailable
        }

        // Bootstrap the GUI application on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LostAndFoundGUI gui = new LostAndFoundGUI();
            gui.setVisible(true);
        });
    }
}
