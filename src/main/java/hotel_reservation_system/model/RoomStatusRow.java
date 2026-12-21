package hotel_reservation_system.model;

public record RoomStatusRow(
        String number,
        String floor,
        String typeId,
        String categoryName,
        String status
) {}
