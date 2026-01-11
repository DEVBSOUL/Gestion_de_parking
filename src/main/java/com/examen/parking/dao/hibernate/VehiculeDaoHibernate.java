package com.examen.parking.dao.hibernate;

import com.examen.parking.dao.IDao;
import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Vehicule;
import com.examen.parking.model.Voiture;
import com.examen.parking.model.Moto;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

/**
 * Hibernate implementation of IDao for Vehicule entity.
 * Uses Hibernate ORM for database operations instead of raw JDBC.
 * Mapping defined in Vehicule.hbm.xml.
 */
public class VehiculeDaoHibernate implements IDao<Vehicule> {
    private SessionFactory sessionFactory;

    /**
     * Constructor with SessionFactory injection.
     * 
     * @param sessionFactory Hibernate SessionFactory instance
     */
    public VehiculeDaoHibernate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Creates a new Vehicule in the database.
     * 
     * @param vehicule Vehicule object to persist
     * @throws ParkingException if vehicule already exists or database error
     */
    @Override
    public void create(Vehicule vehicule) throws ParkingException {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            
            // Check if vehicule already exists
            Vehicule existing = session.get(Vehicule.class, vehicule.getMatricule());
            if (existing != null) {
                throw new ParkingException("Véhicule avec matricule " + vehicule.getMatricule() + " existe déjà");
            }
            
            // Save the vehicule
            session.save(vehicule);
            transaction.commit();
            
            System.out.println("✅ Hibernate: Véhicule " + vehicule.getMatricule() + " créé");
        } catch (ParkingException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new ParkingException("Erreur Hibernate lors de la création: " + e.getMessage());
        }
    }

    /**
     * Retrieves all Vehicules from database.
     * 
     * @return List of all Vehicule objects
     * @throws ParkingException if database error
     */
    @Override
    public List<Vehicule> readAll() throws ParkingException {
        try (Session session = sessionFactory.openSession()) {
            // HQL query to get all vehicles
            Query<Vehicule> query = session.createQuery("FROM Vehicule", Vehicule.class);
            List<Vehicule> vehicules = query.list();
            
            System.out.println("📊 Hibernate: " + vehicules.size() + " véhicules chargés");
            return vehicules;
        } catch (Exception e) {
            throw new ParkingException("Erreur Hibernate lors de la lecture: " + e.getMessage());
        }
    }

    /**
     * Finds a Vehicule by its matricule (license plate).
     * 
     * @param matricule License plate number
     * @return Vehicule object or null if not found
     * @throws ParkingException if database error
     */
    @Override
    public Vehicule readByMatricule(String matricule) throws ParkingException {
        try (Session session = sessionFactory.openSession()) {
            // Use get() method with primary key
            Vehicule vehicule = session.get(Vehicule.class, matricule);
            
            if (vehicule != null) {
                System.out.println("🔍 Hibernate: Véhicule " + matricule + " trouvé");
            } else {
                System.out.println("⚠️ Hibernate: Véhicule " + matricule + " non trouvé");
            }
            
            return vehicule;
        } catch (Exception e) {
            throw new ParkingException("Erreur Hibernate lors de la recherche: " + e.getMessage());
        }
    }

    /**
     * Deletes a Vehicule by its matricule.
     * 
     * @param matricule License plate number
     * @throws ParkingException if vehicule not found or database error
     */
    @Override
    public void delete(String matricule) throws ParkingException {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            
            // Find the vehicule
            Vehicule vehicule = session.get(Vehicule.class, matricule);
            if (vehicule == null) {
                throw new ParkingException("Véhicule non trouvé avec matricule: " + matricule);
            }
            
            // Delete the vehicule
            session.delete(vehicule);
            transaction.commit();
            
            System.out.println("🗑️ Hibernate: Véhicule " + matricule + " supprimé");
        } catch (ParkingException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new ParkingException("Erreur Hibernate lors de la suppression: " + e.getMessage());
        }
    }

    /**
     * Updates the exit date (date_sortie) for a vehicle.
     * This method marks a vehicle as exited without deleting it.
     * 
     * @param matricule License plate number
     * @throws ParkingException if vehicule not found or database error
     */
    public void updateDateSortie(String matricule) throws ParkingException {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            
            // HQL update query to set date_sortie to current timestamp
            String hql = "UPDATE Vehicule SET dateSortie = CURRENT_TIMESTAMP " +
                        "WHERE matricule = :matricule AND dateSortie IS NULL";
            
            int rowsAffected = session.createQuery(hql)
                                     .setParameter("matricule", matricule)
                                     .executeUpdate();
            
            if (rowsAffected == 0) {
                throw new ParkingException("Véhicule non trouvé ou déjà sorti: " + matricule);
            }
            
            transaction.commit();
            System.out.println("✅ Hibernate: Date de sortie mise à jour pour " + matricule);
        } catch (ParkingException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new ParkingException("Erreur Hibernate lors de la mise à jour: " + e.getMessage());
        }
    }

    /**
     * Gets all vehicles with their entry and exit dates.
     * Returns a map where key=matricule, value=Timestamp array [date_entree, date_sortie].
     * 
     * @return Map of matricule to timestamp array
     * @throws ParkingException if database error
     */
    public java.util.Map<String, java.sql.Timestamp[]> getAllVehiclesWithDates() throws ParkingException {
        try (Session session = sessionFactory.openSession()) {
            String hql = "SELECT v.matricule, v.dateEntree, v.dateSortie FROM Vehicule v";
            
            @SuppressWarnings("unchecked")
            List<Object[]> results = session.createQuery(hql).list();
            
            java.util.Map<String, java.sql.Timestamp[]> vehiclesData = new java.util.HashMap<>();
            
            for (Object[] row : results) {
                String matricule = (String) row[0];
                java.sql.Timestamp entryTime = (java.sql.Timestamp) row[1];
                java.sql.Timestamp exitTime = (java.sql.Timestamp) row[2];
                vehiclesData.put(matricule, new java.sql.Timestamp[]{entryTime, exitTime});
            }
            
            System.out.println("📊 Hibernate: " + vehiclesData.size() + " véhicules avec dates chargés");
            return vehiclesData;
        } catch (Exception e) {
            throw new ParkingException("Erreur Hibernate lors du chargement des dates: " + e.getMessage());
        }
    }
}
