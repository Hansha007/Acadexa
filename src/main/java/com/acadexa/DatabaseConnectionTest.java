package com.acadexa;

import com.acadexa.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Temporarily verifies that Acadexa can connect to its configured database.
 */
public class DatabaseConnectionTest {

    /**
     * Attempts to open and close a database connection.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection()) {
        } catch (SQLException exception) {
            System.err.println(
                    "Acadexa database connection failed. Check the database configuration and availability.");
            return;
        }

        System.out.println("Acadexa database connection successful!");
    }
}
