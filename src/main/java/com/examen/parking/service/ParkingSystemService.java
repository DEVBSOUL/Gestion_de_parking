package com.examen.parking.service;

import com.examen.parking.dao.IDao;
import com.examen.parking.dao.ParkingDAO;
import com.examen.parking.dao.jdbc.VehiculeDaoJdbc;
import com.examen.parking.model.Vehicule;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;
import com.examen.parking.exception.ParkingException;
import java.util.List;
import java.util.Map;
import java.sql.Timestamp;

/**
 * Service complet pour gérer tout le système de parking
 */
public class ParkingSystemService {
    private IDao<Vehicule> vehiculeDao;
    private ParkingDAO parkingDAO;
    private static final int MAX_CAPACITY = 100;

    public ParkingSystemService(IDao<Vehicule> vehiculeDao, ParkingDAO parkingDAO) {
        this.vehiculeDao = vehiculeDao;
        this.parkingDAO = parkingDAO;
    }

    // ===== GESTION DES VÉHICULES =====
    
    /**
     * Ajouter un véhicule au parking
     */
    public void ajouterVehicule(Vehicule vehicule) throws ParkingException {
        try {
            // Vérifier si la plaque existe déjà
            List<Vehicule> all = vehiculeDao.readAll();
            for (Vehicule v : all) {
                if (v.getMatricule().equalsIgnoreCase(vehicule.getMatricule())) {
                    throw new ParkingException("Véhicule avec plaque " + vehicule.getMatricule() + " existe déjà");
                }
            }

            // Vérifier capacité
            if (all.size() >= MAX_CAPACITY) {
                throw new ParkingException("Parking plein - Capacité maximale: " + MAX_CAPACITY);
            }

            // Ajouter à la base de données
            vehiculeDao.create(vehicule);
            
            // Créer un ticket
            parkingDAO.createTicket(vehicule.getMatricule(), System.currentTimeMillis());
        } catch (ParkingException e) {
            throw e;
        }
    }

    /**
     * Retirer un véhicule du parking
     */
    public void retirerVehicule(String matricule) throws ParkingException {
        try {
            // Vérifier si le véhicule existe
            Vehicule vehicule = vehiculeDao.readByMatricule(matricule);
            if (vehicule == null) {
                throw new ParkingException("Véhicule avec plaque " + matricule + " non trouvé");
            }

            // Fermer le ticket
            parkingDAO.closeTicket(matricule);

            // Mettre à jour la date de sortie (NE PAS SUPPRIMER)
            if (vehiculeDao instanceof com.examen.parking.dao.jdbc.VehiculeDaoJdbc) {
                ((com.examen.parking.dao.jdbc.VehiculeDaoJdbc) vehiculeDao).updateDateSortie(matricule);
                System.out.println("✅ Date de sortie mise à jour pour: " + matricule);
            }
        } catch (ParkingException e) {
            throw e;
        }
    }

    /**
     * Obtenir tous les véhicules
     */
    public List<Vehicule> obtenirTousLesVehicules() throws ParkingException {
        return vehiculeDao.readAll();
    }

    /**
     * Obtenir un véhicule par sa plaque
     */
    public Vehicule obtenirVehicule(String matricule) throws ParkingException {
        return vehiculeDao.readByMatricule(matricule);
    }

    // ===== GESTION DES PLACES =====

    /**
     * Obtenir le nombre total de places
     */
    public int obtenirCapaciteTotale() {
        return MAX_CAPACITY;
    }

    /**
     * Obtenir le nombre de places occupées
     */
    public int obtenirPlacesOccupees() throws ParkingException {
        return vehiculeDao.readAll().size();
    }

    /**
     * Obtenir le nombre de places disponibles
     */
    public int obtenirPlacesDisponibles() throws ParkingException {
        return MAX_CAPACITY - obtenirPlacesOccupees();
    }

    /**
     * Obtenir le pourcentage d'occupation
     */
    public double obtenirPourcentageOccupation() throws ParkingException {
        return (double) obtenirPlacesOccupees() / MAX_CAPACITY * 100;
    }

    // ===== GESTION DES TICKETS =====

    /**
     * Obtenir tous les tickets
     */
    public List<?> obtenirTousLesTickets() throws ParkingException {
        return parkingDAO.getAllTickets();
    }

    /**
     * Obtenir un ticket par plaque
     */
    public Object obtenirTicketParPlaque(String matricule) throws ParkingException {
        // Temporarily return null - interface method may not be implemented in all DAO implementations
        return null;
    }

    /**
     * Vérifier si le parking est plein
     */
    public boolean estParkingPlein() throws ParkingException {
        return obtenirPlacesOccupees() >= MAX_CAPACITY;
    }

    /**
     * Vérifier si le parking est vide
     */
    public boolean estParkingVide() throws ParkingException {
        return obtenirPlacesOccupees() == 0;
    }

    /**
     * Obtenir les statistiques du parking
     */
    public String obtenirStatistiques() throws ParkingException {
        int total = obtenirCapaciteTotale();
        int occupes = obtenirPlacesOccupees();
        int libres = obtenirPlacesDisponibles();
        double pourcentage = obtenirPourcentageOccupation();

        return String.format(
            "📊 STATISTIQUES DU PARKING\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "Capacité totale: %d places\n" +
            "Places occupées: %d (%.1f%%)\n" +
            "Places libres: %d\n" +
            "Taux d'occupation: %.1f%%",
            total, occupes, (double)occupes/total*100, libres, pourcentage
        );
    }

    /**
     * Charger toutes les données des véhicules avec leurs dates (pour restauration)
     */
    public Map<String, Timestamp[]> chargerDonneesVehicules() throws ParkingException {
        if (vehiculeDao instanceof VehiculeDaoJdbc) {
            return ((VehiculeDaoJdbc) vehiculeDao).getAllVehiclesWithDates();
        }
        return new java.util.HashMap<>();
    }
}
