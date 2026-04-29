package com.acadpulse.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * =====================================================
 * DBConnection.java - Singleton Database Connection
 * =====================================================
 * Manages a single SQLite database connection.
 * Uses the Singleton pattern to ensure only one
 * connection is open at a time (resource efficiency).
 *
 * FIX: Made thread-safe with synchronized keyword
 * to prevent race conditions when SwingWorker threads
 * call getConnection() concurrently.
 * =====================================================
 */
public class DBConnection {

    private static final String DB_URL = "jdbc:sqlite:acadpulse.db";
    private static Connection connection = null;

    private DBConnection() {}

    /**
     * Returns the active database connection.
     * Creates one if it doesn't exist yet or was closed.
     * Thread-safe: synchronized to prevent race conditions.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                // Enable foreign key support (SQLite has it OFF by default!)
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
                System.out.println("[DB] ✓ Connected to SQLite database: acadpulse.db");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "SQLite JDBC Driver not found!\n" +
                    "Fix: Add sqlite-jdbc-3.x.x.jar to your project's Build Path.\n" +
                    "Download from: https://github.com/xerial/sqlite-jdbc/releases", e
                );
            }
        }
        return connection;
    }

    /**
     * Closes the database connection.
     * Always call this when the application exits.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("[DB] Connection closed successfully.");
            } catch (SQLException e) {
                System.err.println("[DB] Error while closing connection: " + e.getMessage());
            }
        }
    }
}
