package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Vehicule;
import java.util.ArrayList;
import java.util.List;

/*
Generate DAO for Vehicule (abstract class):
- implements IDao<Vehicule>
- private List<Vehicule> to store in-memory
- create(Vehicule v): Add vehicle, throw if already exists
- readAll(): Return all vehicles
- readByMatricule(String matricule): Find by matricule, throw if not found
- delete(String matricule): Remove by matricule, throw if not found
- Use ParkingException for errors
*/

public class VehiculeDao implements IDao<Vehicule> {
    private final List<Vehicule> data = new ArrayList<>();

    @Override
    public void create(Vehicule object) throws ParkingException {
        if (object == null) {
            throw new ParkingException("Véhicule ne peut pas être null");
        }
        // Check if vehicle with same matricule already exists
        for (Vehicule v : data) {
            if (v.getMatricule() != null && v.getMatricule().equals(object.getMatricule())) {
                throw new ParkingException("Véhicule avec matricule " + object.getMatricule() + " existe déjà");
            }
        }
        data.add(object);
    }

    @Override
    public List<Vehicule> readAll() throws ParkingException {
        return new ArrayList<>(data);
    }

    @Override
    public Vehicule readByMatricule(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }
        for (Vehicule v : data) {
            if (v.getMatricule() != null && v.getMatricule().equals(matricule)) {
                return v;
            }
        }
        throw new ParkingException("Véhicule non trouvé avec matricule: " + matricule);
    }

    @Override
    public void delete(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }
        for (int i = 0; i < data.size(); i++) {
            Vehicule v = data.get(i);
            if (v.getMatricule() != null && v.getMatricule().equals(matricule)) {
                data.remove(i);
                return;
            }
        }
        throw new ParkingException("Véhicule non trouvé avec matricule: " + matricule);
    }
}
