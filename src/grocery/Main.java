package grocery;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use system look and feel for native feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            DatabaseManager db = new DatabaseManager();
            LoginFrame login = new LoginFrame(db);
            login.setVisible(true);
        });
    }
}
