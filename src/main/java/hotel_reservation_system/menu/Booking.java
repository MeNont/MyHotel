package hotel_reservation_system.menu;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import hotel_reservation_system.database.RoomDAO;
import hotel_reservation_system.model.RoomModel;
import hotel_reservation_system.util.GetInput;

public class Booking {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static void printMenu(LocalDate checkIn, LocalDate checkOut, int guestCount) {
        System.out.println("Welcome to Hotel");
        System.out.println("[1] Check In: " + (checkIn != null ? checkIn.format(formatter) : ""));
        if(checkIn != null) {
            System.out.println("[2] Check Out: " + (checkOut != null ? checkOut.format(formatter) : ""));
        }
        System.out.println("[3] Guest Count: " + (guestCount != 0 ? guestCount : ""));
        System.out.println("[4] Search");
        System.out.println("[5] Exit");
    }

    public static void boot() {
        boolean run = true;
        int selection = 0;
        LocalDate checkIn = null, checkOut = null;
        int guestCount = 0;

        while(run) {
            printMenu(checkIn, checkOut, guestCount);
            selection = GetInput.getInt("Selection: ", 1, 5);

            switch(selection) {
                case 1:
                    while (true) {
                        LocalDate tempIn = GetInput.getDate("Enter check in date as dd-mm-yyyy: ");

                        if (!tempIn.isBefore(LocalDate.now())) {
                            checkIn = tempIn;
                            checkOut = null;
                            break;
                        }
        
                        System.out.println("Check in date cannot be in the past!");
                    }
                    break;
                case 2:
                    if (checkIn == null) {
                        System.out.println("Please select Check In date first!");
                        break;
                    }

                    while (true) {
                        LocalDate tempOut = GetInput.getDate("Enter check out date as dd-mm-yyyy: ");
                        if (tempOut.isAfter(checkIn)) {
                            checkOut = tempOut;
                            break;
                        }
                        System.out.println("Check out date must be after check in " + checkIn.format(formatter) + "!");
                    }

                    break;
                case 3:
                    guestCount = GetInput.getInt("Enter total guest count: ", 1, 9);
                    break;
                case 4:
                    if(checkIn == null || checkOut == null || guestCount == 0) {
                        System.out.println("Please fill missing informations!");
                    } else {
                        try {
                            List<RoomModel> rooms = RoomDAO.checkRoomsForBooking(checkIn, checkOut, guestCount);

                            if (rooms.isEmpty()) {
                                System.out.println("No available rooms found for these dates.");
                            } else {
                                System.out.println("\n--- Available Rooms ---");
                                for (int i = 0; i < rooms.size(); i++) {
                                    RoomModel r = rooms.get(i);
                                    System.out.printf("[%d] %s | Max %d Guests | %.2f TL/night | %s (%d rooms available)%n",
                                        (i + 1), r.display_name(), r.capacity(), r.nightlyPrice(), r.bedDescription(), r.availableCount());
                                }
                            }
                        } catch (java.sql.SQLException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    GetInput.waitEnter();
                    break;
                case 5:
                    
                    run = false;
                    break;
            }
        }
    }
}
