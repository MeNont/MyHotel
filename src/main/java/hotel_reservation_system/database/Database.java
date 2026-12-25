package hotel_reservation_system.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private static final String CONFIG_FILE = "/home/mertc/Projects/hotel_reservation/src/main/java/hotel_reservation_system/config.properties";
    private static Connection connection = null;

    private Database() {}

    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Properties props = new Properties();
                try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
                    props.load(fis);
                } catch (IOException e) {
                    throw new SQLException("Database configuration could not be read.", e);
                }

                String url = props.getProperty("db.url");
                String user = props.getProperty("db.user");
                String password = props.getProperty("db.password");
                if (url == null || url.isBlank()) {
                    throw new SQLException("Database configuration is missing db.url.");
                }

                System.out.println("Connecting to database...");
                connection = DriverManager.getConnection(url, user, password);
                System.out.println("Connected to database!");
            }
            return connection;
        } catch (SQLException e) {
            connection = null;
            throw new SQLException("Database connection failed: " + e.getMessage(), e);
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
