package hotel_reservation_system.menu;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.ReservationModel;
import hotel_reservation_system.util.GetInput;

public class Reservation {
    private static boolean run = true;
    
    private static void updateReservation(String resID, String newStatus) {
        if(ReservationDAO.updateReservation(resID, newStatus)) {
            System.out.println("Reservation updated!");
        }
    }

    private static void deleteReservation(String resID) {
        System.out.println("Are you sure to delete reservation " + resID);
        System.out.println("Y/N");
        String choice = GetInput.getString("Choice: ");
        if(choice.equalsIgnoreCase("Y")) {
            if(ReservationDAO.deleteReservation(resID)) {
                System.out.println("Reservation deleted!");
            }
        }
    }

    private static void addPaymentReservation(String resID) {
        int selection = 0;
        String paymentType = null;
        Double paidAmount = 0.0;

        System.out.printf("Select Payment Type\n[1] Cash\n[2] Credit Card\n[3] Bank Transfer\n");
        selection = GetInput.getInt("Selection: ", 1, 3);

        switch(selection) {
            case 1:
                paymentType = "cash";
                break;
            case 2:
                paymentType = "credit_card";
                break;
            case 3:
                paymentType = "bank_transfer";
                break;
        }

        paidAmount = GetInput.getDouble("Enter paid amount: ");

        if(ReservationDAO.addPaymentReservation(resID, paymentType, paidAmount)) {
            System.out.println("Payment added!");
        }
    }

    private static void searchReservation(String gName, String gSurname) {
        int selection = 0;
        ReservationModel res = ReservationDAO.checkGuestReservation(gName, gSurname);
        if(res == null) {
            System.out.println("Reservation not found/NULL");
            return;
        }

        while(run) {
            System.out.println(res.id());
            System.out.printf("[1] Pending\n[2] Confirmed\n[3] Check In\n[4] Check Out\n[5] Canceled\n[6] Payment\n[7] Delete\n[8] Exit\n");
            selection = GetInput.getInt("Selection: ", 1, 8);

            switch(selection) {
                case 1:
                    updateReservation(res.id(), "pending");
                    break;
                case 2:
                    updateReservation(res.id(), "confirmed");
                    break;
                case 3:
                    updateReservation(res.id(), "checked_in");
                    break;
                case 4:
                    updateReservation(res.id(), "checked_out");
                    break;
                case 5:
                    updateReservation(res.id(), "cancelled");
                    break;
                case 6:
                    addPaymentReservation(res.id());
                    break;
                case 7:
                    deleteReservation(res.id());
                    break;
                case 8:
                    run = false;
                    break;
            }
        }
    }
    
    public static void boot() {
        String gName = GetInput.getString("Enter guest name for search reservation: ");
        String gSurname = GetInput.getString("Enter guest surname for search reservation: ");
        searchReservation(gName, gSurname);

    }
}
