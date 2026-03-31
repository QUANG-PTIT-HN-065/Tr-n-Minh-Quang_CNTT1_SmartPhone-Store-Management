package Ulity;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static DBConnection instance;

    private static final String URL = "jdbc:mysql://localhost:3306/smartphone_store_management";
    private static final String USER = "root";
    private static final String PASSWORD = "Ngocquyen@2007";

    private DBConnection() {}

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException("DB connection error", e);
        }
    }

    public static boolean isMissingTableError(Exception e) {
        Throwable current = e;
        while (current != null) {
            if (current instanceof SQLException sqlException) {
                if ("42S02".equals(sqlException.getSQLState())) {
                    return true;
                }
                String message = sqlException.getMessage();
                if (message != null && message.toLowerCase().contains("doesn't exist")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }
}
