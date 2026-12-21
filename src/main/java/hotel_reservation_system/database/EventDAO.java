package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import hotel_reservation_system.model.EventAreaOption;
import hotel_reservation_system.model.EventBookingRow;

public class EventDAO {

    public static List<EventBookingRow> listBookings() throws SQLException {
        List<EventBookingRow> rows = new ArrayList<>();
        String sql = """
            SELECT b.id, a.name, g.name AS guest_name, g.surname, b.guest_count,
                   b.price, b.start_time, b.end_time
            FROM event_bookings b
            JOIN event_areas a ON a.id = b.area_id
            JOIN guests g ON g.id = b.guest_id
            ORDER BY b.start_time DESC;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new EventBookingRow(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("guest_name") + " " + rs.getString("surname"),
                        rs.getInt("guest_count"),
                        rs.getBigDecimal("price"),
                        rs.getString("start_time"),
                        rs.getString("end_time")
                ));
            }
        }

        return rows;
    }

    public static List<EventAreaOption> listAreas() throws SQLException {
        List<EventAreaOption> areas = new ArrayList<>();
        String sql = "SELECT id, name, daily_price FROM event_areas ORDER BY name";

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                areas.add(new EventAreaOption(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("daily_price")
                ));
            }
        }

        return areas;
    }

    public static String createBooking(
            String areaId,
            BigDecimal price,
            String nationalId,
            String name,
            String surname,
            String phone,
            String email,
            int guestCount,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) throws SQLException {
        Connection connection = Database.getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);

        try {
            String guestId = GuestDAO.findIdByNationalId(connection, nationalId);
            if (guestId == null) {
                guestId = GuestDAO.insertGuest(connection, nationalId, name, surname, phone, email);
            }
            if (guestId == null) {
                throw new SQLException("Guest record could not be created.");
            }

            String sql = """
                INSERT INTO event_bookings(
                    type, area_id, guest_id, guest_count, price, description, start_time, end_time
                ) VALUES ('daily', ?, ?, ?, ?, ?, ?, ?)
                RETURNING id;
            """;

            String bookingId = null;
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, areaId);
                pstmt.setString(2, guestId);
                pstmt.setInt(3, guestCount);
                pstmt.setBigDecimal(4, price);
                if (description == null || description.isBlank()) {
                    pstmt.setString(5, null);
                } else {
                    pstmt.setString(5, description);
                }
                pstmt.setTimestamp(6, Timestamp.valueOf(startTime));
                pstmt.setTimestamp(7, Timestamp.valueOf(endTime));

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        bookingId = rs.getString("id");
                    }
                }
            }

            if (bookingId == null) {
                throw new SQLException("Event booking could not be created.");
            }

            connection.commit();
            return bookingId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }
}
