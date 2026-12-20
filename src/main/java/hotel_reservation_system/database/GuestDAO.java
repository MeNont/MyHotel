package hotel_reservation_system.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GuestDAO {

    public static String findIdByNationalId(Connection connection, String nationalId) throws SQLException {
        String sql = """
            SELECT id
            FROM guests
            WHERE national_id = ?;
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nationalId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                }
            }
        }

        return null;
    }

    public static String insertGuest(
            Connection connection,
            String nationalId,
            String name,
            String surname,
            String phone,
            String email
    ) throws SQLException {
        String sql = """
            INSERT INTO guests(national_id, name, surname, phone, email)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id;
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nationalId);
            pstmt.setString(2, name);
            pstmt.setString(3, surname);
            pstmt.setString(4, phone);
            if (email == null || email.isBlank()) {
                pstmt.setString(5, null);
            } else {
                pstmt.setString(5, email);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                }
            }
        }

        return null;
    }
}
