package hotel_reservation_system.model;
import java.math.BigDecimal;

public record RoomModel(
    String type_id,
    String display_name,
    int capacity,
    BigDecimal nightlyPrice,
    String bedDescription,
    int availableCount,
    BigDecimal campaignStayPrice,
    String campaignId
) {
    public boolean hasCampaign() {
        return campaignId != null && campaignStayPrice != null;
    }
}
