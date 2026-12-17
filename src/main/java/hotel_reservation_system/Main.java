package hotel_reservation_system;

import javax.swing.SwingUtilities;

import hotel_reservation_system.database.Database;
import hotel_reservation_system.ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        //Swing
        Database.getConnection();
        //HotelSystem.boot();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

        //Database.closeConnection();
    }
}