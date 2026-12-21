package hotel_reservation_system.model;

import java.math.BigDecimal;

public record EventAreaOption(
        String id,
        String name,
        BigDecimal dailyPrice
) {
    @Override
    public String toString() {
        return name + " - " + dailyPrice + " TL";
    }
}
