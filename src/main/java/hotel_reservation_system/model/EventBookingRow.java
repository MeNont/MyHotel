package hotel_reservation_system.model;

import java.math.BigDecimal;

public record EventBookingRow(
        String id,
        String areaName,
        String guestName,
        int guestCount,
        BigDecimal price,
        String startTime,
        String endTime
) {}
