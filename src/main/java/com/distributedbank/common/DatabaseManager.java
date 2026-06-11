package com.distributedbank.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:bank_system.db";
    private static final String SCHEMA_FILE = "db/schema.sql"; // define schema file path

    private static Connection instance;

    private DatabaseManager() {}

    /**
     * Returns a singleton connection to the database.
     * Ensures foreign keys are enabled.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                // Load SQLite JDBC driver
                Class.forName("org.sqlite.JDBC");

                // Open the connection
                instance = DriverManager.getConnection(DB_URL);

                // Enable foreign key support
                instance.createStatement().execute("PRAGMA foreign_keys = ON;");

                // Initialize schema only once, if tables do not exist
                initializeDatabase(instance);

                System.out.println("Database connected: " + DB_URL);

            } catch (ClassNotFoundException e) {
                throw new SQLException("SQLite Driver not found.", e);
            }
        }
        return instance;
    }

    /**
     * Initializes the database schema from SCHEMA_FILE.
     * Does NOT re-run schema on every new connection.
     */
    private static void initializeDatabase(Connection conn) {
    try {
        if (Files.exists(Paths.get(SCHEMA_FILE))) {
            String sql = new String(Files.readAllBytes(Paths.get(SCHEMA_FILE)));
            String[] statements = sql.split(";"); // Split by semicolon

            try (Statement stmt = conn.createStatement()) {
                for (String s : statements) {
                    if (!s.trim().isEmpty()) {
                        stmt.execute(s.trim());
                    }
                }
            }

            System.out.println("Database schema checked/initialized.");
        } else {
            System.out.println("Schema file not found at " + SCHEMA_FILE);
        }
    } catch (IOException e) {
        throw new RuntimeException("Failed to read schema file: " + SCHEMA_FILE, e);
    } catch (SQLException e) {
        System.out.println("Database check: Tables already exist or schema error. Continuing...");
    }
}
    
}
