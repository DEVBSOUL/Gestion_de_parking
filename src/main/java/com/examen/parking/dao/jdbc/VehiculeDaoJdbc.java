package com.examen.parking.dao.jdbc;

import com.examen.parking.dao.IDao;
import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Vehicule;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;
import com.examen.parking.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
Create a JDBC DAO class for Vehicule:

- Class name: VehiculeDaoJdbc
- Package: dao.jdbc
- Implements IDao<Vehicule>
- Uses DatabaseConnection
- Table: vehicules(matricule, type)

Methods:
- create(Vehicule v) → INSERT INTO vehicules
- readAll() → SELECT * FROM vehicules
- readByMatricule(String m)
- delete(String m)

- Use PreparedStatement
- Map type "Voiture" and "Moto" to classes
- Throw ParkingException for business errors
*/

public class VehiculeDaoJdbc implements IDao<Vehicule> {
    private static final String TABLE = "vehicules";
    private static final String CREATE_TABLE_SQL = 
        "CREATE TABLE IF NOT EXISTS " + TABLE + " (" +
        "  matricule VARCHAR(50) PRIMARY KEY," +
        "  type VARCHAR(20) NOT NULL," +
        "  date_entree TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
        "  date_sortie TIMESTAMP NULL" +
        ")";

    public VehiculeDaoJdbc() {
        // Initialize table if needed
        try {
            Connection conn = DatabaseConnection.getConnection();
            conn.createStatement().execute(CREATE_TABLE_SQL);
            
            // Ajouter la colonne date_entree si elle n'existe pas déjà
            try {
                conn.createStatement().execute(
                    "ALTER TABLE " + TABLE + " ADD COLUMN date_entree TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                );
            } catch (SQLException e) {
                // Ignore si la colonne existe déjà
            }
            
            // Ajouter la colonne date_sortie si elle n'existe pas déjà
            try {
                conn.createStatement().execute(
                    "ALTER TABLE " + TABLE + " ADD COLUMN date_sortie TIMESTAMP NULL"
                );
            } catch (SQLException e) {
                // Ignore si la colonne existe déjà
            }
        } catch (SQLException e) {
            System.err.println("Warning: Could not create table: " + e.getMessage());
        }
    }

    @Override
    public void create(Vehicule object) throws ParkingException {
        if (object == null || object.getMatricule() == null) {
            throw new ParkingException("Véhicule ou matricule ne peut pas être null");
        }

        String sql = "INSERT INTO " + TABLE + " (matricule, type, date_entree) VALUES (?, ?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, object.getMatricule());
            pstmt.setString(2, object.getType());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                throw new ParkingException("Véhicule avec matricule " + object.getMatricule() + " existe déjà");
            }
            throw new ParkingException("Erreur lors de l'insertion du véhicule: " + e.getMessage());
        }
    }

    @Override
    public List<Vehicule> readAll() throws ParkingException {
        List<Vehicule> vehicules = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Vehicule v = mapResultSetToVehicule(rs);
                vehicules.add(v);
            }

        } catch (SQLException e) {
            throw new ParkingException("Erreur lors de la lecture des véhicules: " + e.getMessage());
        }

        return vehicules;
    }

    @Override
    public Vehicule readByMatricule(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }

        String sql = "SELECT * FROM " + TABLE + " WHERE matricule = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, matricule);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToVehicule(rs);
                }
            }

            throw new ParkingException("Véhicule non trouvé avec matricule: " + matricule);

        } catch (SQLException e) {
            throw new ParkingException("Erreur lors de la recherche du véhicule: " + e.getMessage());
        }
    }

    @Override
    public void delete(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }

        // Mettre à jour la date de sortie avant de supprimer
        updateDateSortie(matricule);

        String sql = "DELETE FROM " + TABLE + " WHERE matricule = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, matricule);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new ParkingException("Véhicule non trouvé avec matricule: " + matricule);
            }

        } catch (SQLException e) {
            throw new ParkingException("Erreur lors de la suppression du véhicule: " + e.getMessage());
        }
    }

    /**
     * Met à jour la date de sortie d'un véhicule
     * 
     * @param matricule la plaque du véhicule
     * @throws ParkingException si erreur lors de la mise à jour
     */
    public void updateDateSortie(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }

        String sql = "UPDATE " + TABLE + " SET date_sortie = NOW() WHERE matricule = ? AND date_sortie IS NULL";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, matricule);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new ParkingException("Erreur lors de la mise à jour de la date de sortie: " + e.getMessage());
        }
    }

    /**
     * Récupère tous les véhicules avec leurs dates (pour restauration au démarrage)
     */
    public java.util.Map<String, java.sql.Timestamp[]> getAllVehiclesWithDates() throws ParkingException {
        java.util.Map<String, java.sql.Timestamp[]> vehiclesData = new java.util.LinkedHashMap<>();
        String sql = "SELECT matricule, date_entree, date_sortie FROM " + TABLE;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String matricule = rs.getString("matricule");
                java.sql.Timestamp entryTime = rs.getTimestamp("date_entree");
                java.sql.Timestamp exitTime = rs.getTimestamp("date_sortie");
                vehiclesData.put(matricule, new java.sql.Timestamp[]{entryTime, exitTime});
            }
            
            System.out.println("📊 DAO: " + vehiclesData.size() + " véhicules chargés depuis MySQL");

        } catch (SQLException e) {
            throw new ParkingException("Erreur lors du chargement des données: " + e.getMessage());
        }

        return vehiclesData;
    }

    /**
     * Maps a ResultSet row to a Vehicule object based on the type.
     * 
     * @param rs ResultSet with columns: matricule, type
     * @return Voiture or Moto depending on type value
     * @throws SQLException if database access error occurs
     */
    private Vehicule mapResultSetToVehicule(ResultSet rs) throws SQLException {
        String matricule = rs.getString("matricule");
        String type = rs.getString("type");

        if ("Voiture".equals(type)) {
            return new Voiture(matricule);
        } else if ("Moto".equals(type)) {
            return new Moto(matricule);
        } else {
            // Default to Voiture if type is unknown
            return new Voiture(matricule);
        }
    }
}
