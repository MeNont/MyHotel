package hotel_reservation_system.model;

import java.math.BigDecimal;

public record AppliedCampaign(
        String id,
        BigDecimal stayPrice
) {}
