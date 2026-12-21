package hotel_reservation_system.database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {

    public static String getAccountPassword(String username) {
        String hashedPassword = null;
        
        String sql = """
            SELECT password
            FROM users
            WHERE username = ? AND is_active = true;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    hashedPassword = rs.getString("password");
                }
            }
        } catch (SQLException e) {
            System.out.println("Listing error!");
            e.printStackTrace();
        }

        return  hashedPassword;
    }

    public static String getAccountRole(String username) {
        String role = null;

        String sql = """
            SELECT role
            FROM users
            WHERE username = ? AND is_active = true;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    role = rs.getString("role");
                }
            }
        } catch (SQLException e) {
            System.out.println("Role read error!");
            e.printStackTrace();
        }

        return role;
    }
}
