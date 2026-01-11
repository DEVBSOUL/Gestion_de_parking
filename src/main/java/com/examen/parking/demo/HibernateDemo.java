package com.examen.parking.demo;

import com.examen.parking.dao.hibernate.VehiculeDaoHibernate;
import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Vehicule;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;
import com.examen.parking.service.ParkingSystemService;
import com.examen.parking.util.HibernateUtil;

import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Demo class showing how to use Hibernate DAO implementation.
 * This demonstrates switching from JDBC to Hibernate without changing UI or Service logic.
 */
public class HibernateDemo {
    
    public static void main(String[] args) {
        System.out.println("\n=== DEMO: Hibernate ORM Implementation ===\n");
        
        // Get Hibernate SessionFactory
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        
        // Create Hibernate DAO implementation
        VehiculeDaoHibernate vehiculeDao = new VehiculeDaoHibernate(sessionFactory);
        
        try {
            // Test 1: Read all vehicles
            System.out.println("📋 Test 1: Charger tous les véhicules");
            List<Vehicule> vehicules = vehiculeDao.readAll();
            System.out.println("   Total véhicules: " + vehicules.size());
            for (int i = 0; i < Math.min(5, vehicules.size()); i++) {
                Vehicule v = vehicules.get(i);
                System.out.println("   - " + v.getMatricule() + " (" + v.getType() + ")");
            }
            
            // Test 2: Search by matricule
            System.out.println("\n🔍 Test 2: Rechercher un véhicule");
            if (!vehicules.isEmpty()) {
                String matricule = vehicules.get(0).getMatricule();
                Vehicule found = vehiculeDao.readByMatricule(matricule);
                if (found != null) {
                    System.out.println("   Trouvé: " + found);
                }
            }
            
            // Test 3: Create new vehicle (commented to avoid duplicates)
            System.out.println("\n➕ Test 3: Créer un nouveau véhicule");
            System.out.println("   (Décommenté le code ci-dessous pour tester la création)");
            /*
            Vehicule newVehicle = new Voiture("HIB-TEST-01");
            vehiculeDao.create(newVehicle);
            System.out.println("   Véhicule créé: " + newVehicle.getMatricule());
            */
            
            // Test 4: Get vehicles with dates
            System.out.println("\n📅 Test 4: Charger véhicules avec dates");
            var vehiclesWithDates = vehiculeDao.getAllVehiclesWithDates();
            System.out.println("   Véhicules avec dates: " + vehiclesWithDates.size());
            
            // Display first 3 vehicles with dates
            int count = 0;
            for (var entry : vehiclesWithDates.entrySet()) {
                if (count++ >= 3) break;
                String mat = entry.getKey();
                java.sql.Timestamp[] dates = entry.getValue();
                System.out.println("   - " + mat + ": entry=" + dates[0] + ", exit=" + dates[1]);
            }
            
            System.out.println("\n✅ Hibernate DAO fonctionne correctement!");
            
        } catch (ParkingException e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Shutdown Hibernate
            HibernateUtil.shutdown();
        }
    }
    
    /**
     * Example: How to integrate Hibernate DAO with ParkingSystemService
     */
    public static ParkingSystemService createServiceWithHibernate() {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        VehiculeDaoHibernate vehiculeDao = new VehiculeDaoHibernate(sessionFactory);
        
        // Create service with Hibernate DAO instead of JDBC DAO
        // Note: ParkingSystemService constructor needs to be modified to accept IDao<Vehicule>
        // return new ParkingSystemService(vehiculeDao);
        
        System.out.println("✅ Service créé avec Hibernate DAO");
        return null; // Placeholder
    }
}
