package hotel_reservation_system.util;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class GetInput {
    private static final Scanner scanner = new Scanner(System.in);

    private GetInput() {}

    public static int getInt(String message, int min, int max) {
        int num = 0;
        while(true) {
            System.out.printf(message);
            String input = scanner.nextLine().trim();

            try {
                num = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Enter valid number!");
            }

            if(num >= min && num <= max) {
                return  num;
            } else {
                System.out.println("Enter valid number between " + min + " and " + max + "!");
            }
        }
    }

    public static double getDouble(String message) {
        double num = 0.0;

        while(true) {
            System.out.printf(message);
            String input = scanner.nextLine().trim();

            try {
                num = Double.parseDouble(input);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Enter valid number!");
            }
        }

        return num;
    }

    public static String getString(String message) {
        while(true) {
            System.out.printf(message);
            String input = scanner.nextLine().trim();
            if(!input.isEmpty()) {
                return  input;
            }
            System.out.println("Enter valid text!");
        }
    }

    public static LocalDate getDate(String message) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate date = null;

        while(date == null) {
            System.out.printf(message);
            String input = scanner.nextLine().trim();

            try {
                date = LocalDate.parse(input, format);
            } catch (DateTimeParseException e) {
                System.out.println("Enter valid date!");
            }
        }

        return date;
    }

    public static void waitEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}