package hotel_reservation_system;

import java.awt.Color;
import java.sql.SQLException;

import javax.swing.SwingUtilities;

import hotel_reservation_system.database.Database;
import hotel_reservation_system.ui.MainFrame;
import hotel_reservation_system.ui.component.AlertDialog;

public class Main {
    public static void main(String[] args) {
        String connectionError = null;
        try {
            Database.getConnection();
        } catch (SQLException e) {
            connectionError = e.getMessage();
        }

        String error = connectionError;
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            if (error != null) {
                AlertDialog.show(frame, "Database Error", error, new Color(184, 72, 64));
            }
        });
    }
}
