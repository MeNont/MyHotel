package hotel_reservation_system.database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ListGuests {
    
    public static void list() {
        String sql = "SELECT * FROM guests";

        try (Statement stmt = Database.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("Values");
            while(rs.next()) {
                System.out.printf("ID: %s | Ad Soyad: %s %s | Tel: %s | Email: %s | Created At: %s%n",
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("surname"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("created_at"));
            }
        } catch(SQLException e) {
            System.out.println("Listing error");
            e.printStackTrace();
        }
    }
}
