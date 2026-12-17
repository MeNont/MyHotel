package hotel_reservation_system.model;

import java.time.LocalDate;

public record SearchCriteria(
        LocalDate checkIn,
        LocalDate checkOut,
        int guestCount
) {}
