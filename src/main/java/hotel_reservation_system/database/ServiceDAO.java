package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import hotel_reservation_system.model.CatalogItem;
import hotel_reservation_system.model.ServiceOrderRow;

public class ServiceDAO {

    public static List<String> categories() throws SQLException {
        List<String> categories = new ArrayList<>();
        String sql = """
            SELECT DISTINCT category
            FROM service_catalog
            ORDER BY category;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        }

        return categories;
    }

    public static List<CatalogItem> catalog() throws SQLException {
        List<CatalogItem> items = new ArrayList<>();
        String sql = """
            SELECT id, category, product, price
            FROM service_catalog
            ORDER BY category, product;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                items.add(new CatalogItem(
                        rs.getString("id"),
                        rs.getString("category"),
                        rs.getString("product"),
                        rs.getBigDecimal("price")
                ));
            }
        }

        return items;
    }

    public static List<ServiceOrderRow> listForReservation(String reservationId) throws SQLException {
        List<ServiceOrderRow> rows = new ArrayList<>();
        String sql = """
            SELECT rs.id, rs.service_id, sc.product, rs.quantity, rs.price
            FROM reservation_services rs
            JOIN service_catalog sc ON sc.id = rs.service_id
            WHERE rs.reservation_id = ?
            ORDER BY rs.ordered_at;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reservationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ServiceOrderRow(
                            rs.getString("id"),
                            rs.getString("service_id"),
                            rs.getString("product"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("price")
                    ));
                }
            }
        }

        return rows;
    }

    public static void addService(String reservationId, CatalogItem item, int quantity) throws SQLException {
        BigDecimal price = item.price().multiply(BigDecimal.valueOf(quantity));
        String sql = """
            INSERT INTO reservation_services(reservation_id, service_id, quantity, price)
            VALUES (?, ?, ?, ?);
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reservationId);
            pstmt.setString(2, item.id());
            pstmt.setInt(3, quantity);
            pstmt.setBigDecimal(4, price);
            pstmt.executeUpdate();
        }
    }

    public static void updateService(String orderId, CatalogItem item, int quantity) throws SQLException {
        BigDecimal price = item.price().multiply(BigDecimal.valueOf(quantity));
        String sql = """
            UPDATE reservation_services
            SET service_id = ?, quantity = ?, price = ?
            WHERE id = ?;
        """;

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, item.id());
            pstmt.setInt(2, quantity);
            pstmt.setBigDecimal(3, price);
            pstmt.setString(4, orderId);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Service order not found.");
            }
        }
    }

    public static void deleteService(String orderId) throws SQLException {
        String sql = "DELETE FROM reservation_services WHERE id = ?";

        try (PreparedStatement pstmt = Database.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, orderId);
            if (pstmt.executeUpdate() == 0) {
                throw new SQLException("Service order not found.");
            }
        }
    }
}
