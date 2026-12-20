package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import hotel_reservation_system.model.ReservationModel;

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
            BigDecimal nightlyPrice,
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

            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            BigDecimal price = nightlyPrice.multiply(BigDecimal.valueOf(nights));
            String reservationId = insertReservation(
                    connection,
                    roomNumber,
                    guestId,
                    guestCount,
                    price,
                    checkIn,
                    checkOut
            );
            if (reservationId == null) {
                throw new SQLException("Reservation record could not be created.");
            }

            insertReservationGuest(connection, reservationId, guestId);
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
            LocalDate checkOut
    ) throws SQLException {
        String sql = """
            INSERT INTO reservations(
                room_number, guest_id, guest_count, price, check_in, check_out, status
            ) VALUES (?, ?, ?, ?, ?, ?, 'pending')
            RETURNING id;
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            pstmt.setString(2, guestId);
            pstmt.setInt(3, guestCount);
            pstmt.setBigDecimal(4, price);
            pstmt.setObject(5, checkIn);
            pstmt.setObject(6, checkOut);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("id");
                }
            }
        }

        return null;
    }

    private static void insertReservationGuest(
            Connection connection,
            String reservationId,
            String guestId
    ) throws SQLException {
        String sql = """
            INSERT INTO reservation_guests(reservation_id, guest_id)
            VALUES (?, ?);
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, reservationId);
            pstmt.setString(2, guestId);
            pstmt.executeUpdate();
        }
    }
}
