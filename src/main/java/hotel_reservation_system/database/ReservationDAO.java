package hotel_reservation_system.database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
}
