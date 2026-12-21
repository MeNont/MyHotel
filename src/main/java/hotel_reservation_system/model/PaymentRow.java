package hotel_reservation_system.model;

import java.math.BigDecimal;

public record PaymentRow(
        String id,
        String type,
        BigDecimal amount,
        String completedAt
) {}
