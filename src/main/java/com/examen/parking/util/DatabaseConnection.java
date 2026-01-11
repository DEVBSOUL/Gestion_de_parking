package com.examen.parking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton JDBC database connection manager.
 * Provides a single static connection to MySQL database for the parking system.
 * 
 * Usage:                                                                                                           
 *   Connection conn = DatabaseConnection.getConnection();
 */
public class DatabaseConnection {
    private static Connection connection;
    
    // Database configuration
    private static final String URL = "jdbc:mysql://localhost:3306/parking_db";
    private static final String USER = "root";
    private static final String PASSWORD = "0645451929";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    /**
     * Gets or creates a singleton connection to the database.
     * 
     * @return A Connection object to the MySQL database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load MySQL JDBC Driver (optional for newer drivers)
                try {
                    Class.forName(DRIVER);
                } catch (ClassNotFoundException e) {
                    System.err.println("Warning: MySQL JDBC Driver class not found, attempting direct connection");
                }
                
                // Create new connection
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✔ Database connection established");
            } catch (SQLException e) {
                System.err.println("❌ SQL Error: " + e.getMessage());
                throw new SQLException("Failed to connect to database", e);
            }
        }
        return connection;
    }
    
    /**
     * Closes the database connection.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✔ Database connection closed");
            } catch (SQLException e) {
                System.err.println("❌ Error closing connection: " + e.getMessage());
            }
        }
    }
}
