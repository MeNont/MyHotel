package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ManagementDAO {

    public static List<String[]> listRoomCategories() throws SQLException {
        return query("SELECT code, display_name FROM room_categories ORDER BY code", 2);
    }

    public static void deleteRoomCategory(String code) throws SQLException {
        delete("room_categories", "code", code);
    }

    public static void saveRoomCategory(String code, String displayName, boolean update) throws SQLException {
        String sql = update
                ? "UPDATE room_categories SET display_name = ? WHERE code = ?"
                : "INSERT INTO room_categories(code, display_name) VALUES (?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            if (update) {
                pstmt.setString(1, displayName);
                pstmt.setString(2, code);
            } else {
                pstmt.setString(1, code);
                pstmt.setString(2, displayName);
            }
            pstmt.executeUpdate();
        }
    }

    public static List<String[]> listRoomTypes() throws SQLException {
        return query("""
            SELECT id, category_code, capacity, price, bed_description
            FROM room_types
            ORDER BY id
        """, 5);
    }

    public static void deleteRoomType(String id) throws SQLException {
        delete("room_types", "id", id);
    }

    public static void saveRoomType(
            String id,
            String categoryCode,
            int capacity,
            BigDecimal price,
            String bedDescription,
            boolean update
    ) throws SQLException {
        String sql = update
                ? "UPDATE room_types SET category_code = ?, capacity = ?, price = ?, bed_description = ? WHERE id = ?"
                : "INSERT INTO room_types(id, category_code, capacity, price, bed_description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            if (update) {
                pstmt.setString(1, categoryCode);
                pstmt.setInt(2, capacity);
                pstmt.setBigDecimal(3, price);
                pstmt.setString(4, bedDescription);
                pstmt.setString(5, id);
            } else {
                pstmt.setString(1, id);
                pstmt.setString(2, categoryCode);
                pstmt.setInt(3, capacity);
                pstmt.setBigDecimal(4, price);
                pstmt.setString(5, bedDescription);
            }
            pstmt.executeUpdate();
        }
    }

    public static List<String[]> listRooms() throws SQLException {
        return query("SELECT number, floor, type_id, status FROM rooms ORDER BY number", 4);
    }

    public static List<String> listFloors() throws SQLException {
        List<String> floors = new ArrayList<>();
        String sql = "SELECT DISTINCT floor FROM rooms ORDER BY floor";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                floors.add(rs.getString("floor"));
            }
        }
        return floors;
    }

    public static void deleteRoom(String number) throws SQLException {
        delete("rooms", "number", number);
    }

    public static void saveRoom(String number, String floor, String typeId, String status, boolean update)
            throws SQLException {
        String sql = update
                ? "UPDATE rooms SET floor = ?, type_id = ?, status = ? WHERE number = ?"
                : "INSERT INTO rooms(number, floor, type_id, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            if (update) {
                pstmt.setString(1, floor);
                pstmt.setString(2, typeId);
                pstmt.setString(3, status);
                pstmt.setString(4, number);
            } else {
                pstmt.setString(1, number);
                pstmt.setString(2, floor);
                pstmt.setString(3, typeId);
                pstmt.setString(4, status);
            }
            pstmt.executeUpdate();
        }
    }

    public static List<String[]> listCampaigns() throws SQLException {
        return query("""
            SELECT id, room_type_id, type, discount, start_time, end_time
            FROM campaigns
            ORDER BY start_time DESC
        """, 6);
    }

    public static void deleteCampaign(String id) throws SQLException {
        delete("campaigns", "id", id);
    }

    public static void saveCampaign(
            String id,
            String roomTypeId,
            String type,
            BigDecimal discount,
            LocalDateTime startTime,
            LocalDateTime endTime,
            boolean update
    ) throws SQLException {
        String sql = update
                ? "UPDATE campaigns SET room_type_id = ?, type = ?, discount = ?, start_time = ?, end_time = ? WHERE id = ?"
                : "INSERT INTO campaigns(id, room_type_id, type, discount, start_time, end_time) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            if (update) {
                pstmt.setString(1, roomTypeId);
                pstmt.setString(2, type);
                pstmt.setBigDecimal(3, discount);
                pstmt.setTimestamp(4, Timestamp.valueOf(startTime));
                pstmt.setTimestamp(5, Timestamp.valueOf(endTime));
                pstmt.setString(6, id);
            } else {
                pstmt.setString(1, id);
                pstmt.setString(2, roomTypeId);
                pstmt.setString(3, type);
                pstmt.setBigDecimal(4, discount);
                pstmt.setTimestamp(5, Timestamp.valueOf(startTime));
                pstmt.setTimestamp(6, Timestamp.valueOf(endTime));
            }
            pstmt.executeUpdate();
        }
    }

    public static List<String[]> listServiceCategories() throws SQLException {
        return query("SELECT category FROM service_categories ORDER BY category", 1);
    }

    public static void deleteServiceCategory(String category) throws SQLException {
        delete("service_categories", "category", category);
    }

    public static void addServiceCategory(String category) throws SQLException {
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(
                "INSERT INTO service_categories(category) VALUES (?)")) {
            pstmt.setString(1, category);
            pstmt.executeUpdate();
        }
    }

    public static void updateServiceCategory(String oldCategory, String newCategory) throws SQLException {
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(
                "UPDATE service_categories SET category = ? WHERE category = ?")) {
            pstmt.setString(1, newCategory);
            pstmt.setString(2, oldCategory);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Record not found.");
            }
        }
    }

    public static List<String[]> listCatalog() throws SQLException {
        return query("SELECT id, category, product, price FROM service_catalog ORDER BY category, product, id", 4);
    }

    public static void deleteCatalog(String id) throws SQLException {
        delete("service_catalog", "id", id);
    }

    public static void saveCatalog(String id, String category, String product, BigDecimal price, boolean update)
            throws SQLException {
        String sql = update
                ? "UPDATE service_catalog SET category = ?, product = ?, price = ? WHERE id = ?"
                : "INSERT INTO service_catalog(category, product, price) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            if (update) {
                pstmt.setString(1, category);
                pstmt.setString(2, product);
                pstmt.setBigDecimal(3, price);
                pstmt.setString(4, id);
            } else {
                pstmt.setString(1, category);
                pstmt.setString(2, product);
                pstmt.setBigDecimal(3, price);
            }
            pstmt.executeUpdate();
        }
    }

    public static List<String[]> listEventAreas() throws SQLException {
        return query("""
            SELECT id, name, capacity, hourly_price, daily_price
            FROM event_areas
            ORDER BY name
        """, 5);
    }

    public static void deleteEventArea(String id) throws SQLException {
        delete("event_areas", "id", id);
    }

    public static void saveEventArea(
            String id,
            String name,
            int capacity,
            BigDecimal hourlyPrice,
            BigDecimal dailyPrice,
            boolean update
    ) throws SQLException {
        String sql = update
                ? "UPDATE event_areas SET name = ?, capacity = ?, hourly_price = ?, daily_price = ? WHERE id = ?"
                : "INSERT INTO event_areas(name, capacity, hourly_price, daily_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            if (update) {
                pstmt.setString(1, name);
                pstmt.setInt(2, capacity);
                pstmt.setBigDecimal(3, hourlyPrice);
                pstmt.setBigDecimal(4, dailyPrice);
                pstmt.setString(5, id);
            } else {
                pstmt.setString(1, name);
                pstmt.setInt(2, capacity);
                pstmt.setBigDecimal(3, hourlyPrice);
                pstmt.setBigDecimal(4, dailyPrice);
            }
            pstmt.executeUpdate();
        }
    }

    public static List<String[]> listUsers() throws SQLException {
        return query("""
            SELECT id, username, role,
                   CASE WHEN is_active THEN 'true' ELSE 'false' END
            FROM users
            ORDER BY username
        """, 4);
    }

    public static void deleteUser(String id) throws SQLException {
        delete("users", "id", id);
    }

    public static void saveUser(
            String id,
            String username,
            String passwordHash,
            String role,
            boolean active,
            boolean update
    ) throws SQLException {
        if (update) {
            String sql = passwordHash == null
                    ? "UPDATE users SET username = ?, role = ?, is_active = ? WHERE id = ?"
                    : "UPDATE users SET username = ?, password = ?, role = ?, is_active = ? WHERE id = ?";
            try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
                pstmt.setString(1, username);
                if (passwordHash == null) {
                    pstmt.setString(2, role);
                    pstmt.setBoolean(3, active);
                    pstmt.setString(4, id);
                } else {
                    pstmt.setString(2, passwordHash);
                    pstmt.setString(3, role);
                    pstmt.setBoolean(4, active);
                    pstmt.setString(5, id);
                }
                pstmt.executeUpdate();
            }
            return;
        }

        String sql = "INSERT INTO users(username, password, role, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            pstmt.setString(3, role);
            pstmt.setBoolean(4, active);
            pstmt.executeUpdate();
        }
    }

    private static void delete(String table, String column, String id) throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE " + column + " = ?";
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, id);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Record not found.");
            }
        }
    }

    private static List<String[]> query(String sql, int columnCount) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String[] row = new String[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = rs.getString(i + 1);
                }
                rows.add(row);
            }
        }
        return rows;
    }
}
