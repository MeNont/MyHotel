package hotel_reservation_system.model;

import java.math.BigDecimal;

public record PaymentSummary(
        BigDecimal roomPrice,
        BigDecimal serviceTotal,
        BigDecimal paid
) {
    public BigDecimal remaining() {
        return roomPrice.add(serviceTotal).subtract(paid);
    }
}
