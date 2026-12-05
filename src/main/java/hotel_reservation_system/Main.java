package hotel_reservation_system;

import hotel_reservation_system.database.Database;

public class Main {
    public static void main(String[] args) {
        Database.getConnection();
        HotelSystem.boot();
        Database.closeConnection();
    }
}