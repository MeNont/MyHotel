package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import hotel_reservation_system.model.AppliedCampaign;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.ReservationModel;
import hotel_reservation_system.model.ReservationRow;

public class ReservationDAO {
    
    public static ReservationModel checkGuestReservation(String gName, String gSurname) {
        ReservationModel res = null;

        String sql = """
            SELECT r.id
            FROM reservations r
            JOIN guests g ON r.guest_id = g.id
            WHERE g.name ILIKE ? AND g.surname ILIKE ?
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, gName);
            pstmt.setString(2, gSurname);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()) {
                    res = new ReservationModel(rs.getString("id"));
                } else {
                    System.out.println("There is not any matching record!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Reservation Check Error!");
            e.printStackTrace();
        }

        return  res;
    }

    public static boolean updateReservation(String resID, String newStatus) {
        boolean success = false;

        String sql = """
            UPDATE reservations
            SET status = ?
            WHERE id = ?;        
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setString(2, resID);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                success = true;
            } else {
                System.out.println("No record found to update!");
            }
        } catch (SQLException e) {
            System.out.println("Reservation Update Error!");
            e.printStackTrace();
        }

        return success;
    }

    public static boolean deleteReservation(String resID) {
        boolean success = false;

        String sql = """
            DELETE FROM reservations
            WHERE id = ?;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, resID);

            int affectedRows = pstmt.executeUpdate();

            if(affectedRows > 0) {
                success = true;
            } else {
                System.out.println("No record found to delete!");
            }
        } catch (SQLException e) {
            System.out.println("Reservation Delete Error");
            e.printStackTrace();
        }

        return success;
    }

    public static boolean addPaymentReservation(String resID, String paymentType, Double paidAmount) {
        boolean success = false;

        String sql = """
            INSERT INTO payments(reservation_id, type, amount) VALUES
            (?, ?, ?);
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, resID);
            pstmt.setString(2, paymentType);
            pstmt.setDouble(3, paidAmount);

            int affectedRows = pstmt.executeUpdate();

            if(affectedRows > 0) {
                success = true;
            } else {
                System.out.println("Adding record failed!");
            }

        } catch (SQLException e) {
            System.out.println("Payment Add Error");
            e.printStackTrace();
        }

        return success;
    }

    public static String createBooking(
            String roomTypeId,
            LocalDate checkIn,
            LocalDate checkOut,
            int guestCount,
            String nationalId,
            String name,
            String surname,
            String phone,
            String email
    ) throws SQLException {
        Connection connection = Database.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is not available.");
        }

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

            String roomNumber = RoomDAO.findAvailableRoomNumber(connection, roomTypeId, checkIn, checkOut);
            if (roomNumber == null) {
                throw new SQLException("No available room left for this type.");
            }

            BigDecimal nightlyPrice = CampaignDAO.roomTypePrice(connection, roomTypeId);
            AppliedCampaign campaign = CampaignDAO.bestForStay(
                    connection,
                    roomTypeId,
                    nightlyPrice,
                    checkIn,
                    checkOut
            );
            String reservationId = insertReservation(
                    connection,
                    roomNumber,
                    guestId,
                    guestCount,
                    campaign.stayPrice(),
                    checkIn,
                    checkOut,
                    campaign.id()
            );
            if (reservationId == null) {
                throw new SQLException("Reservation record could not be created.");
            }

            connection.commit();
            return reservationId;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    private static String insertReservation(
            Connection connection,
            String roomNumber,
            String guestId,
            int guestCount,
            BigDecimal price,
            LocalDate checkIn,
            LocalDate checkOut,
            String campaignId
    ) throws SQLException {
        String sql = """
            INSERT INTO reservations(
                room_number, guest_id, guest_count, price, check_in, check_out, status, campaign_id
            ) VALUES (?, ?, ?, ?, ?, ?, 'pending', ?)
            RETURNING id;
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            pstmt.setString(2, guestId);
            pstmt.setInt(3, guestCount);
            pstmt.setBigDecimal(4, price);
            pstmt.setObject(5, checkIn);
            pstmt.setObject(6, checkOut);
            pstmt.setString(7, campaignId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                }
            }
        }

        return null;
    }

    public static List<ReservationRow> search(String text) throws SQLException {
        List<ReservationRow> rows = new ArrayList<>();
        String pattern = "%" + text.trim() + "%";

        String sql = """
            SELECT r.id, g.name, g.surname, r.room_number, r.check_in, r.check_out,
                   r.guest_count, r.price, r.status
            FROM reservations r
            JOIN guests g ON g.id = r.guest_id
            WHERE ? = ''
               OR r.id ILIKE ?
               OR g.name ILIKE ?
               OR g.surname ILIKE ?
               OR r.room_number ILIKE ?
            ORDER BY r.created_at DESC;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, text.trim());
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            pstmt.setString(5, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(readRow(rs));
                }
            }
        }

        return rows;
    }

    public static ReservationRow findById(String reservationId) throws SQLException {
        String sql = """
            SELECT r.id, g.name, g.surname, r.room_number, r.check_in, r.check_out,
                   r.guest_count, r.price, r.status
            FROM reservations r
            JOIN guests g ON g.id = r.guest_id
            WHERE r.id = ?;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reservationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return readRow(rs);
                }
            }
        }

        return null;
    }

    public static ReservationRow findCurrentByRoom(String roomNumber) throws SQLException {
        String sql = """
            SELECT r.id, g.name, g.surname, r.room_number, r.check_in, r.check_out,
                   r.guest_count, r.price, r.status
            FROM reservations r
            JOIN guests g ON g.id = r.guest_id
            WHERE r.room_number = ?
              AND r.status IN ('pending', 'confirmed', 'checked_in')
            ORDER BY CASE r.status WHEN 'checked_in' THEN 0 ELSE 1 END, r.check_in
            LIMIT 1;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return readRow(rs);
                }
            }
        }

        return null;
    }

    private static ReservationRow readRow(ResultSet rs) throws SQLException {
        return new ReservationRow(
                rs.getString("id"),
                rs.getString("name") + " " + rs.getString("surname"),
                rs.getString("room_number"),
                rs.getObject("check_in", LocalDate.class),
                rs.getObject("check_out", LocalDate.class),
                rs.getInt("guest_count"),
                rs.getBigDecimal("price"),
                rs.getString("status")
        );
    }

    public static void changeStatus(String reservationId, String newStatus) throws SQLException {
        Connection connection = Database.getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);

        try {
            String roomNumber = null;
            String findSql = "SELECT room_number FROM reservations WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(findSql)) {
                pstmt.setString(1, reservationId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        roomNumber = rs.getString("room_number");
                    }
                }
            }

            if (roomNumber == null) {
                throw new SQLException("Reservation not found.");
            }

            String updateSql = "UPDATE reservations SET status = ? WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(updateSql)) {
                pstmt.setString(1, newStatus);
                pstmt.setString(2, reservationId);
                pstmt.executeUpdate();
            }

            if ("checked_in".equals(newStatus)) {
                updateRoomStatus(connection, roomNumber, "occupied");
            } else if ("checked_out".equals(newStatus)) {
                updateRoomStatus(connection, roomNumber, "dirty");
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    public static List<GuestModel> extraGuests(String reservationId) throws SQLException {
        List<GuestModel> guests = new ArrayList<>();
        String sql = """
            SELECT g.id, g.national_id, g.name, g.surname, g.phone, g.email
            FROM reservation_guests rg
            JOIN guests g ON g.id = rg.guest_id
            WHERE rg.reservation_id = ?
            ORDER BY g.name, g.surname;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reservationId);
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

    public static void addExtraGuest(
            String reservationId,
            String nationalId,
            String name,
            String surname,
            String phone,
            String email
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
                INSERT INTO reservation_guests(reservation_id, guest_id)
                VALUES (?, ?);
            """;
            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, reservationId);
                pstmt.setString(2, guestId);
                pstmt.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    private static void updateRoomStatus(Connection connection, String roomNumber, String status) throws SQLException {
        String sql = "UPDATE rooms SET status = ? WHERE number = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, roomNumber);
            pstmt.executeUpdate();
        }
    }
}
