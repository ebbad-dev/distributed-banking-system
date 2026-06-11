package com.distributedbank.common;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @Test
    void testGetConnection_notNullAndOpen() throws Exception {
        Connection connection = DatabaseManager.getConnection();

        assertNotNull(connection, "Connection should not be null");
        assertFalse(connection.isClosed(), "Connection should be open");
    }

    @Test
    void testSingletonConnection() throws Exception {
        Connection c1 = DatabaseManager.getConnection();
        Connection c2 = DatabaseManager.getConnection();

        assertSame(c1, c2, "DatabaseManager should return the same connection instance");
    }

    @Test
    void testForeignKeysEnabled() throws Exception {
        Connection connection = DatabaseManager.getConnection();

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA foreign_keys;")) {

            assertTrue(rs.next());
            int enabled = rs.getInt(1);

            assertEquals(1, enabled, "Foreign keys should be enabled");
        }
    }

    @Test
    void testSchemaInitialized() throws Exception {
        Connection connection = DatabaseManager.getConnection();

        // Replace with an actual table name from schema.sql
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type='table';")) {

            assertTrue(rs.next(), "At least one table should exist in the database");
        }
    }
}

