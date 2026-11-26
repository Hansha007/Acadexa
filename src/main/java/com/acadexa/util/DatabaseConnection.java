package com.acadexa.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides connections to the Acadexa database using environment configuration.
 */
public final class DatabaseConnection {

    /**
     * Prevents creating instances of this utility class.
     */
    private DatabaseConnection() {
    }

    /**
     * Opens a database connection using the Acadexa database environment variables.
     *
     * @return an open database connection
     * @throws SQLException if required configuration is missing or the database connection fails
     */
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("ACADEXA_DB_URL");
        String username = System.getenv("ACADEXA_DB_USER");
        String password = System.getenv("ACADEXA_DB_PASSWORD");

        List<String> missingConfiguration = new ArrayList<>();
        if (url == null || url.isBlank()) {
            missingConfiguration.add("ACADEXA_DB_URL");
        }
        if (username == null || username.isBlank()) {
            missingConfiguration.add("ACADEXA_DB_USER");
        }
        if (password == null || password.isBlank()) {
            missingConfiguration.add("ACADEXA_DB_PASSWORD");
        }
        if (!missingConfiguration.isEmpty()) {
            throw new SQLException(
                    "Missing or blank required database configuration: "
                            + String.join(", ", missingConfiguration) + ".");
        }

        return DriverManager.getConnection(url, username, password);
    }
}
