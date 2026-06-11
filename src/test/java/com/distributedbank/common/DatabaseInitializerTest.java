package com.distributedbank.common;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseInitializerTest {

    @Test
    void shouldInitializeDatabaseAndLoadDataIfEmpty() throws Exception {

        // Run initializer
        DatabaseInitializer.initializeDatabase();

        // Verify DB state
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1️⃣ Verify banks table exists
            ResultSet tableRs = stmt.executeQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='banks'"
            );

            assertTrue(tableRs.next(), "banks table should exist");

            // 2️⃣ Verify data is present
            ResultSet countRs = stmt.executeQuery("SELECT COUNT(*) FROM banks");

            assertTrue(countRs.next(), "COUNT query should return result");
            assertTrue(countRs.getInt(1) > 0, "banks table should contain initial data");
        }
    }
}
