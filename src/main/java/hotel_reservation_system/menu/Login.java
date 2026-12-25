package hotel_reservation_system.menu;

import hotel_reservation_system.database.AccountDAO;
import hotel_reservation_system.util.Account;
import hotel_reservation_system.util.GetInput;

public class Login {
    
    private static boolean loginToAccount() {
        System.out.println("Welcome to Hotel");
        String username = GetInput.getString("Username: ");
        String pass = GetInput.getString("Password: ");

        try {
            return authenticate(username, pass);
        } catch (java.sql.SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public static boolean authenticate(String username, String password) throws java.sql.SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return false;
        }

        String hashedPassword = AccountDAO.getAccountPassword(username.trim());
        if (hashedPassword == null) {
            return false;
        }

        return Account.checkPassword(password, hashedPassword);
    }

    public static String loginRole(String username, String password) throws java.sql.SQLException {
        if (!authenticate(username, password)) {
            return null;
        }
        return AccountDAO.getAccountRole(username.trim());
    }

    public static void boot() {
        if(loginToAccount()) {
            System.out.println("Login successful!");
            Reservation.boot();
        } else {
            System.out.println("Login failed!");
        }
    }
}
