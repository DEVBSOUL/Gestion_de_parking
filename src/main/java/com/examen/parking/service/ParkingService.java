package com.examen.parking.service;

import com.examen.parking.dao.IDao;
import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Vehicule;

import java.util.ArrayList;
import java.util.List;

/*
Generate a ParkingService class for the parking system:

- private List<Vehicule> vehicules
- private final int CAPACITE = 2
- Method entrer(Vehicule v) throws ParkingException
    - throws exception if parking is full
    - adds vehicle otherwise
- Method sortir(Vehicule v) throws ParkingException
    - throws exception if vehicle not found
    - removes vehicle otherwise
- Method listerVehicules() returns List<Vehicule>
- Method getCapacite() returns CAPACITE
- Use ParkingException for all business errors
*/

public class ParkingService {
    private final IDao<Vehicule> dao;
    private final int CAPACITE = 2;

    public ParkingService(IDao<Vehicule> dao) {
        this.dao = dao;
    }

    public synchronized void entrer(Vehicule v) throws ParkingException {
        List<Vehicule> current = dao.readAll();
        if (current.size() >= CAPACITE) {
            throw new ParkingException("Parking plein");
        }
        dao.create(v);
    }

    public synchronized void sortir(String matricule) throws ParkingException {
        dao.delete(matricule);
    }

    public synchronized List<Vehicule> listerVehicules() {
        try {
            return dao.readAll();
        } catch (ParkingException e) {
            System.err.println("Erreur lors du listing des véhicules: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public int getCapacite() {
        return CAPACITE;
    }
}
