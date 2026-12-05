package hotel_reservation_system;

import hotel_reservation_system.menu.Booking;
import hotel_reservation_system.menu.Login;
import hotel_reservation_system.util.GetInput;

public class HotelSystem {
    private static boolean run = true;
    private static int selection = 0;
    
    public static void boot() {
        while(run) {
            System.out.println("Hotel Reservation System");
            System.out.println("[1] Booking");
            System.out.println("[2] Login");
            System.out.println("[3] Exit");

            selection = GetInput.getInt("Selection: ", 1, 3);

            switch(selection) {
                case 1:
                    Booking.boot();
                    break;
                case 2:
                    Login.boot();
                    break;
                case 3:
                    run = false;
                    break;
            }
        }
    }
}
