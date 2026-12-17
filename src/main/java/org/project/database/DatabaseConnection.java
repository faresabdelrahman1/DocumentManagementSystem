package org.project.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            System.getenv("DB_URL");

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {

        if (URL == null || USER == null || PASSWORD == null) {
            throw new IllegalStateException(
                    "Database configuration is missing!"
            );
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() {

        try (Connection connection = getConnection()) {

            System.out.println("Connected to Neon PostgreSQL successfully!");

        } catch (Exception e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}

