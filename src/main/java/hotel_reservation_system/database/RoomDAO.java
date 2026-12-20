package hotel_reservation_system.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import hotel_reservation_system.model.RoomModel;

public class RoomDAO {

    public static List<RoomModel> checkRoomsForBooking(LocalDate checkIn, LocalDate checkOut, int guestCount) {
        List<RoomModel> availableRooms = new ArrayList<>();

        String sql = """
            SELECT 
                rt.id AS type_id,
                rc.display_name,
                rt.capacity,
                rt.price,
                rt.bed_description,
                COUNT(r.number) AS available_count
            FROM rooms r
            JOIN room_types rt ON rt.id = r.type_id
            JOIN room_categories rc ON rc.code = rt.category_code
            WHERE r.status <> 'maintenance'
              AND rt.capacity >= ?
              AND NOT EXISTS (
                  SELECT 1
                  FROM reservations res
                  WHERE res.room_number = r.number
                    AND res.status NOT IN ('cancelled', 'checked_out')
                    AND ? < res.check_out
                    AND ? > res.check_in
              )
            GROUP BY rt.id, rc.display_name, rt.capacity, rt.price, rt.bed_description
            ORDER BY rt.price ASC;
            """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, guestCount);
            pstmt.setObject(2, checkIn);
            pstmt.setObject(3, checkOut);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    availableRooms.add(new RoomModel(
                        rs.getString("type_id"),
                        rs.getString("display_name"),
                        rs.getInt("capacity"),
                        rs.getBigDecimal("price"),
                        rs.getString("bed_description"),
                        rs.getInt("available_count")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Listing error!");
            e.printStackTrace();
        }

        return availableRooms;
    }

    public static String findAvailableRoomNumber(
            Connection connection,
            String roomTypeId,
            LocalDate checkIn,
            LocalDate checkOut
    ) throws SQLException {
        String sql = """
            SELECT r.number
            FROM rooms r
            WHERE r.type_id = ?
              AND r.status <> 'maintenance'
              AND NOT EXISTS (
                  SELECT 1
                  FROM reservations res
                  WHERE res.room_number = r.number
                    AND res.status NOT IN ('cancelled', 'checked_out')
                    AND ? < res.check_out
                    AND ? > res.check_in
              )
            ORDER BY r.number
            LIMIT 1
            FOR UPDATE OF r;
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, roomTypeId);
            pstmt.setObject(2, checkIn);
            pstmt.setObject(3, checkOut);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("number");
                }
            }
        }

        return null;
    }
}
