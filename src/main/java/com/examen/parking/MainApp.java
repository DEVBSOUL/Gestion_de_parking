package com.examen.parking;

import com.examen.parking.model.Vehicule;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;
import com.examen.parking.model.PlaceParking;
import com.examen.parking.exception.ParkingException;
import com.examen.parking.service.ParkingService;
import com.examen.parking.dao.IDao;
import com.examen.parking.dao.VehiculeDao;
import com.examen.parking.dao.VoitureDao;
import com.examen.parking.dao.MotoDao;
import com.examen.parking.dao.PlaceParkingDao;
import com.examen.parking.dao.jdbc.VehiculeDaoJdbc;
import com.examen.parking.controller.ParkingController;
import com.examen.parking.controller.ParkingControllerImpl;
import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.dao.ParkingDAO;
import com.examen.parking.dao.jdbc.ParkingDAOJdbc;
import com.examen.parking.ui.ParkingApplicationFrame;

import javax.swing.*;

/**
 * Main application class - demonstrates all phases of parking system
 */
public class MainApp {
    public static void main(String[] args) {
        System.out.println("=== PHASE 1: Parking System Model ===\n");
        
        // Test Voiture
        Vehicule v = new Voiture("123-AB");
        System.out.println(v);
        
        // Test Moto
        Vehicule m = new Moto("456-CD");
        System.out.println(m);
        
        // Test PlaceParking
        PlaceParking place1 = new PlaceParking(1);
        System.out.println("\n" + place1);
        System.out.println("Est libre ? " + place1.estLibre());
        
        place1.stationner(v);
        System.out.println("\nAprès stationnement :");
        System.out.println(place1);
        System.out.println("Est libre ? " + place1.estLibre());
        
        place1.liberer();
        System.out.println("\nAprès libération :");
        System.out.println(place1);
        System.out.println("Est libre ? " + place1.estLibre());
        
        // PHASE 2: Exception Métier and ParkingService test
        System.out.println("\n\n=== PHASE 2: Business Exceptions & ParkingService ===\n");

        ParkingService service = new ParkingService(new VehiculeDaoJdbc());
        Vehicule v1 = new Voiture("123-AB");
        Vehicule v2 = new Voiture("234-BC");
        Vehicule v3 = new Moto("345-CD");

        try {
            service.entrer(v1);
            System.out.println("Entré: " + v1);
            service.entrer(v2);
            System.out.println("Entré: " + v2);
            System.out.println("Tentative d'entrer un 3ème véhicule (doit échouer): " + v3);
            service.entrer(v3); // should throw ParkingException
        } catch (ParkingException e) {
            System.out.println("✔️ Exception capturée → " + e.getMessage());
        }

        System.out.println("\nVéhicules présents:");
        for (Vehicule vv : service.listerVehicules()) {
            System.out.println(vv);
        }

        // Test sortir
        try {
            service.sortir(v1.getMatricule());
            System.out.println("\nSorti: " + v1);
        } catch (ParkingException e) {
            System.out.println("Erreur sortie: " + e.getMessage());
        }

        System.out.println("\nVéhicules après sortie:");
        for (Vehicule vv : service.listerVehicules()) {
            System.out.println(vv);
        }

        // PHASE 3: DAO Testing
        System.out.println("\n\n=== PHASE 3: Data Access Objects (DAO) ===\n");

        VehiculeDao vehiculeDao = new VehiculeDao();
        VoitureDao voitureDao = new VoitureDao();
        MotoDao motoDao = new MotoDao();
        PlaceParkingDao placeParkingDao = new PlaceParkingDao();

        try {
            // Test VehiculeDao
            Vehicule vDAO1 = new Voiture("V-001");
            Vehicule vDAO2 = new Moto("M-001");
            vehiculeDao.create(vDAO1);
            vehiculeDao.create(vDAO2);
            System.out.println("✔ Ajouté 2 véhicules dans VehiculeDao");
            System.out.println("   Total: " + vehiculeDao.readAll().size() + " véhicule(s)");

            // Test readByMatricule
            Vehicule found = vehiculeDao.readByMatricule("V-001");
            System.out.println("✔ Trouvé par matricule: " + found);

            // Test VoitureDao
            Voiture voiture1 = new Voiture("V-002");
            Voiture voiture2 = new Voiture("V-003");
            voitureDao.create(voiture1);
            voitureDao.create(voiture2);
            System.out.println("\n✔ Ajouté 2 voitures dans VoitureDao");
            System.out.println("   Total: " + voitureDao.readAll().size() + " voiture(s)");

            // Test MotoDao
            Moto moto1 = new Moto("M-002");
            motoDao.create(moto1);
            System.out.println("\n✔ Ajouté 1 moto dans MotoDao");
            System.out.println("   Total: " + motoDao.readAll().size() + " moto(s)");

            // Test PlaceParkingDao
            PlaceParking place1DAO = new PlaceParking(1);
            PlaceParking place2DAO = new PlaceParking(2);
            placeParkingDao.create(place1DAO);
            placeParkingDao.create(place2DAO);
            System.out.println("\n✔ Ajouté 2 places de parking dans PlaceParkingDao");
            System.out.println("   Total: " + placeParkingDao.readAll().size() + " place(s)");

            // Test delete
            vehiculeDao.delete("V-001");
            System.out.println("\n✔ Supprimé véhicule V-001");
            System.out.println("   Total: " + vehiculeDao.readAll().size() + " véhicule(s)");

            // Test error: duplicate
            System.out.println("\n📌 Test exception - ajout en doublon:");
            try {
                voitureDao.create(voiture1); // Already exists
            } catch (ParkingException e) {
                System.out.println("   ✔ Exception attendue: " + e.getMessage());
            }

            // Test error: not found
            System.out.println("\n📌 Test exception - suppression inexistant:");
            try {
                motoDao.delete("M-999"); // Does not exist
            } catch (ParkingException e) {
                System.out.println("   ✔ Exception attendue: " + e.getMessage());
            }

        } catch (ParkingException e) {
            System.out.println("❌ Erreur: " + e.getMessage());
        }

        // PHASE 4: JDBC Testing
        System.out.println("\n\n=== PHASE 4: JDBC Data Access ===\n");

        try {
            IDao<Vehicule> dao = new VehiculeDaoJdbc();

            // Test create
            System.out.println("📝 Création de véhicules via JDBC:");
            dao.create(new Voiture("JDBC-01"));
            System.out.println("   ✔ Voiture JDBC-01 créée");
            
            dao.create(new Moto("JDBC-02"));
            System.out.println("   ✔ Moto JDBC-02 créée");

            // Test readAll
            System.out.println("\n📖 Lecture de tous les véhicules:");
            dao.readAll().forEach(veh -> System.out.println("   " + veh));

        } catch (ParkingException e) {
            System.out.println("❌ Erreur JDBC: " + e.getMessage());
        }

        // PHASE 7: UI Swing (Desktop Application)
        System.out.println("\n\n=== PHASE 7: Swing Desktop UI (Multi-Panel Application) ===\n");
        System.out.println("Lancement de l'interface utilisateur avec 6 modules...\n");

        // Create service with JDBC DAO and Parking DAO
        IDao<Vehicule> uiDaoForUI = new VehiculeDaoJdbc();
        ParkingDAO parkingDaoForUI = new ParkingDAOJdbc();
        ParkingSystemService parkingService = new ParkingSystemService(uiDaoForUI, parkingDaoForUI);
        
        // ✅ POINTER ICI : Thread EDT pour Swing
        SwingUtilities.invokeLater(() -> {
            new ParkingApplicationFrame(parkingService);
        });
    }
}
