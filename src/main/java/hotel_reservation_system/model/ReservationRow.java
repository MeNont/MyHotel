package hotel_reservation_system.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservationRow(
        String id,
        String guestName,
        String roomNumber,
        LocalDate checkIn,
        LocalDate checkOut,
        int guestCount,
        BigDecimal price,
        String status
) {}
