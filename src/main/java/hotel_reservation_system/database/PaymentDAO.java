package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import hotel_reservation_system.model.PaymentRow;
import hotel_reservation_system.model.PaymentSummary;

public class PaymentDAO {

    private static final DateTimeFormatter COMPLETED_AT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static List<PaymentRow> listForReservation(String reservationId) throws SQLException {
        return list("reservation_id", reservationId);
    }

    public static List<PaymentRow> listForEvent(String eventBookingId) throws SQLException {
        return list("event_booking_id", eventBookingId);
    }

    public static void updatePayment(String paymentId, String type, BigDecimal amount) throws SQLException {
        String sql = """
            UPDATE payments
            SET type = ?, amount = ?
            WHERE id = ?;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, type);
            pstmt.setBigDecimal(2, amount);
            pstmt.setString(3, paymentId);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Payment not found.");
            }
        }
    }

    public static void deletePayment(String paymentId) throws SQLException {
        String sql = "DELETE FROM payments WHERE id = ?";

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, paymentId);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Payment not found.");
            }
        }
    }

    public static void addPayment(String reservationId, String eventBookingId, String type, BigDecimal amount)
            throws SQLException {
        String sql = """
            INSERT INTO payments(reservation_id, event_booking_id, type, amount)
            VALUES (?, ?, ?, ?);
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            setNullable(pstmt, 1, reservationId);
            setNullable(pstmt, 2, eventBookingId);
            pstmt.setString(3, type);
            pstmt.setBigDecimal(4, amount);
            pstmt.executeUpdate();
        }
    }

    public static PaymentSummary reservationSummary(String reservationId) throws SQLException {
        String sql = """
            SELECT r.price,
                   COALESCE((
                       SELECT SUM(s.price)
                       FROM reservation_services s
                       WHERE s.reservation_id = r.id
                   ), 0) AS service_total,
                   COALESCE((
                       SELECT SUM(p.amount)
                       FROM payments p
                       WHERE p.reservation_id = r.id
                   ), 0) AS paid
            FROM reservations r
            WHERE r.id = ?;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reservationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new PaymentSummary(
                            rs.getBigDecimal("price"),
                            rs.getBigDecimal("service_total"),
                            rs.getBigDecimal("paid")
                    );
                }
            }
        }

        throw new SQLException("Reservation not found.");
    }

    private static void setNullable(PreparedStatement pstmt, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            pstmt.setString(index, null);
        } else {
            pstmt.setString(index, value);
        }
    }

    private static List<PaymentRow> list(String column, String id) throws SQLException {
        List<PaymentRow> rows = new ArrayList<>();
        String sql = """
            SELECT id, type, amount, completed_at
            FROM payments
            WHERE %s = ?
            ORDER BY completed_at DESC;
        """.formatted(column);

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new PaymentRow(
                            rs.getString("id"),
                            rs.getString("type"),
                            rs.getBigDecimal("amount"),
                            formatCompletedAt(rs.getTimestamp("completed_at"))
                    ));
                }
            }
        }

        return rows;
    }

    private static String formatCompletedAt(Timestamp completedAt) {
        if (completedAt == null) {
            return "";
        }
        return completedAt.toLocalDateTime().format(COMPLETED_AT_FORMAT);
    }
}
