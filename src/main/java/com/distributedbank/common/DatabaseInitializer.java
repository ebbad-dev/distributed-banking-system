package com.distributedbank.common;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseInitializer {

    private static final String DATA_FILE = "db/data.sql";

    public static void main(String[] args) {
        initializeDatabase();
    }

    /**
     * Initializes database: schema is handled by DatabaseManager,
     * data.sql is loaded only if banks table is empty.
     */
    public static void initializeDatabase() {
        try (Connection conn = DatabaseManager.getConnection()) { // Use singleton connection

            // Execute data.sql only if banks table is empty
            if (isDatabaseEmpty(conn)) {
                executeSqlScript(conn, DATA_FILE);
                System.out.println("Initial data loaded successfully!");
            } else {
                System.out.println("Database already contains data. Skipping initial load.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    private static boolean isDatabaseEmpty(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM banks")) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (Exception e) {
            return true;
        }
        return true;
    }

    private static void executeSqlScript(Connection conn, String fileName) throws Exception {
        Path filePath = Path.of(fileName);
        if (!Files.exists(filePath)) {
            throw new RuntimeException("SQL file not found: " + filePath.toAbsolutePath());
        }

        // Read all lines from SQL file
        String sqlString = Files.lines(filePath).collect(Collectors.joining("\n"));

        // Split by semicolon to handle multiple statements
        String[] statements = sqlString.split(";");

        try (Statement stmt = conn.createStatement()) {
            for (String sql : statements) {
                if (!sql.trim().isEmpty()) {
                    stmt.execute(sql.trim());
                }
            }
        }
    }
}
