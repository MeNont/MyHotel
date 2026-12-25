package hotel_reservation_system.database;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import hotel_reservation_system.model.AppliedCampaign;

public class CampaignDAO {

    private CampaignDAO() {
    }

    public static AppliedCampaign bestForStay(
            Connection connection,
            String roomTypeId,
            BigDecimal nightlyPrice,
            LocalDate checkIn,
            LocalDate checkOut
    ) throws SQLException {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        BigDecimal basePrice = nightlyPrice.multiply(BigDecimal.valueOf(nights))
                .setScale(2, RoundingMode.HALF_UP);

        String sql = """
            SELECT id, type, discount
            FROM campaigns
            WHERE room_type_id = ?
              AND start_time < ?
              AND end_time >= ?
            """;

        String bestId = null;
        BigDecimal bestPrice = basePrice;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, roomTypeId);
            pstmt.setObject(2, checkOut);
            pstmt.setObject(3, checkIn);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    BigDecimal candidate = applyDiscount(
                            basePrice,
                            rs.getString("type"),
                            rs.getBigDecimal("discount")
                    );
                    if (candidate.compareTo(bestPrice) < 0) {
                        bestPrice = candidate;
                        bestId = rs.getString("id");
                    }
                }
            }
        }

        return new AppliedCampaign(bestId, bestPrice);
    }

    public static BigDecimal roomTypePrice(Connection connection, String roomTypeId) throws SQLException {
        String sql = "SELECT price FROM room_types WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, roomTypeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("price");
                }
            }
        }
        throw new SQLException("Room type not found.");
    }

    static BigDecimal applyDiscount(BigDecimal basePrice, String type, BigDecimal discount) {
        if (type == null || discount == null) {
            return basePrice;
        }

        String normalized = type.trim().toLowerCase();
        BigDecimal result;
        if ("percentage".equals(normalized) || "percent".equals(normalized)) {
            result = basePrice.multiply(BigDecimal.valueOf(100).subtract(discount))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else if ("fixed".equals(normalized)) {
            result = basePrice.subtract(discount);
        } else {
            return basePrice;
        }

        if (result.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return result.setScale(2, RoundingMode.HALF_UP);
    }
}
