package com.examen.parking.dao.jdbc;

import com.examen.parking.dao.ParkingDAO;
import com.examen.parking.exception.ParkingException;
import com.examen.parking.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of ParkingDAO.
 * Stores parking tickets in MySQL database.
 */
public class ParkingDAOJdbc implements ParkingDAO {
    private static final int TOTAL_CAPACITY = 100;
    private static final String TABLE = "parking_tickets";
    private static final String CREATE_TABLE_SQL =
        "CREATE TABLE IF NOT EXISTS " + TABLE + " (" +
        "  ticket_id VARCHAR(100) PRIMARY KEY," +
        "  matricule VARCHAR(50) NOT NULL UNIQUE," +
        "  entry_time BIGINT NOT NULL," +
        "  exit_time BIGINT," +
        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
        ")";

    public ParkingDAOJdbc() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            conn.createStatement().execute(CREATE_TABLE_SQL);
        } catch (SQLException e) {
            System.err.println("Warning: Could not create parking tickets table: " + e.getMessage());
        }
    }

    @Override
    public String createTicket(String matricule, long entryTime) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être vide");
        }

        // Check capacity
        if (getAvailableSpaces() <= 0) {
            throw new ParkingException("Parking plein - aucune place disponible");
        }

        String ticketId = "TICKET-" + matricule + "-" + System.nanoTime();
        String sql = "INSERT INTO " + TABLE + " (ticket_id, matricule, entry_time) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, ticketId);
            pstmt.setString(2, matricule);
            pstmt.setLong(3, entryTime);
            pstmt.executeUpdate();

            return ticketId;

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new ParkingException("Ticket existe déjà pour: " + matricule);
            }
            throw new ParkingException("Erreur création ticket: " + e.getMessage());
        }
    }

    @Override
    public String getTicket(String matricule) throws ParkingException {
        String sql = "SELECT ticket_id, entry_time FROM " + TABLE + " WHERE matricule = ? AND exit_time IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, matricule);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String ticketId = rs.getString("ticket_id");
                    long entryTime = rs.getLong("entry_time");
                    return String.format("Ticket{id='%s', matricule='%s', entryTime=%d}", ticketId, matricule, entryTime);
                }
            }

            throw new ParkingException("Pas de ticket actif pour: " + matricule);

        } catch (SQLException e) {
            throw new ParkingException("Erreur lecture ticket: " + e.getMessage());
        }
    }

    @Override
    public long closeTicket(String matricule) throws ParkingException {
        String sql = "UPDATE " + TABLE + " SET exit_time = ? WHERE matricule = ? AND exit_time IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            long exitTime = System.currentTimeMillis();
            pstmt.setLong(1, exitTime);
            pstmt.setString(2, matricule);

            int updated = pstmt.executeUpdate();
            if (updated == 0) {
                throw new ParkingException("Ticket non trouvé: " + matricule);
            }

            // Calculate duration
            String selectSql = "SELECT entry_time FROM " + TABLE + " WHERE matricule = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, matricule);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        long entryTime = rs.getLong("entry_time");
                        long durationMs = exitTime - entryTime;
                        return durationMs / (1000 * 60); // convert to minutes
                    }
                }
            }

            return 0;

        } catch (SQLException e) {
            throw new ParkingException("Erreur fermeture ticket: " + e.getMessage());
        }
    }

    @Override
    public int getAvailableSpaces() throws ParkingException {
        String sql = "SELECT COUNT(*) as count FROM " + TABLE + " WHERE exit_time IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                int occupied = rs.getInt("count");
                return TOTAL_CAPACITY - occupied;
            }
            return TOTAL_CAPACITY;

        } catch (SQLException e) {
            throw new ParkingException("Erreur vérification disponibilité: " + e.getMessage());
        }
    }

    @Override
    public int getTotalCapacity() {
        return TOTAL_CAPACITY;
    }

    @Override
    public List<String> getAllTickets() throws ParkingException {
        List<String> result = new ArrayList<>();
        String sql = "SELECT ticket_id, matricule, entry_time, exit_time FROM " + TABLE + " WHERE exit_time IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String ticketId = rs.getString("ticket_id");
                String matricule = rs.getString("matricule");
                long entryTime = rs.getLong("entry_time");
                result.add(String.format("Ticket{id='%s', matricule='%s', entryTime=%d}", ticketId, matricule, entryTime));
            }

        } catch (SQLException e) {
            throw new ParkingException("Erreur listing tickets: " + e.getMessage());
        }

        return result;
    }
}
