package hotel_reservation_system.database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {

    public static String getAccountPassword(String username) throws SQLException {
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
        }

        return hashedPassword;
    }

    public static String getAccountRole(String username) throws SQLException {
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
        }

        return role;
    }
}
