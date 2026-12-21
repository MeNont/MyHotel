package hotel_reservation_system.model;

import java.math.BigDecimal;

public record CatalogItem(
        String id,
        String category,
        String product,
        BigDecimal price
) {
    @Override
    public String toString() {
        return product + " - " + price + " TL";
    }
}
