package hotel_reservation_system.menu;

import hotel_reservation_system.database.AccountDAO;
import hotel_reservation_system.util.Account;
import hotel_reservation_system.util.GetInput;

public class Login {
    
    private static boolean loginToAccount() {
        System.out.println("Welcome to Hotel");
        String username = GetInput.getString("Username: ");
        String pass = GetInput.getString("Password: ");

        return Account.checkPassword(pass, AccountDAO.getAccountPassword(username));
    }

    public static void boot() {
        if(loginToAccount()) {
            System.out.println("Login successfull!");
            Reservation.boot();
        } else {
            System.out.println("Login failed!");
        }
    }
}
