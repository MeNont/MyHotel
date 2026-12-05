package hotel_reservation_system.model;

public record GuestModel(
    String id,
    String nationalId,
    String name,
    String surname,
    String phone,
    String email
) {}
