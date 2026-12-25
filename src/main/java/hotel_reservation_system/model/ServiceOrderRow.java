package hotel_reservation_system.model;

import java.math.BigDecimal;

public record ServiceOrderRow(
        String id,
        String serviceId,
        String product,
        int quantity,
        BigDecimal price
) {}
