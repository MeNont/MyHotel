package hotel_reservation_system.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import hotel_reservation_system.model.GuestModel;

public class GuestDAO {

    public static GuestModel findByNationalId(String nationalId) throws SQLException {
        String sql = """
            SELECT id, national_id, name, surname, phone, email
            FROM guests
            WHERE national_id = ?;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, nationalId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new GuestModel(
                            rs.getString("id"),
                            rs.getString("national_id"),
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("phone"),
                            rs.getString("email")
                    );
                }
            }
        }

        return null;
    }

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

    public static List<GuestModel> search(String text) throws SQLException {
        List<GuestModel> guests = new ArrayList<>();
        String pattern = "%" + text.trim() + "%";
        String sql = """
            SELECT id, national_id, name, surname, phone, email
            FROM guests
            WHERE ? = ''
               OR name ILIKE ?
               OR surname ILIKE ?
               OR phone ILIKE ?
               OR national_id ILIKE ?
            ORDER BY name, surname;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, text.trim());
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            pstmt.setString(5, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    guests.add(new GuestModel(
                            rs.getString("id"),
                            rs.getString("national_id"),
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("phone"),
                            rs.getString("email")
                    ));
                }
            }
        }

        return guests;
    }

    public static void updateContact(String guestId, String phone, String email) throws SQLException {
        String sql = "UPDATE guests SET phone = ?, email = ? WHERE id = ?";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, phone);
            if (email == null || email.isBlank()) {
                pstmt.setString(2, null);
            } else {
                pstmt.setString(2, email);
            }
            pstmt.setString(3, guestId);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Guest not found.");
            }
        }
    }

    public static List<String> reservationIds(String guestId) throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = """
            SELECT id
            FROM reservations
            WHERE guest_id = ?
            UNION
            SELECT reservation_id
            FROM reservation_guests
            WHERE guest_id = ?
            ORDER BY 1 DESC;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, guestId);
            pstmt.setString(2, guestId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getString("id"));
                }
            }
        }

        return ids;
    }
}
