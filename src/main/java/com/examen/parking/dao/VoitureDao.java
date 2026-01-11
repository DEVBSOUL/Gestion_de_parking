package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Voiture;
import java.util.ArrayList;
import java.util.List;

/*
Generate DAO for Voiture:
- implements IDao<Voiture>
- private List<Voiture> to store in-memory
- create(Voiture v): Add vehicle, throw if already exists
- readAll(): Return all Voitures
- readByMatricule(String matricule): Find by matricule, throw if not found
- delete(String matricule): Remove by matricule, throw if not found
- Use ParkingException for errors
*/

public class VoitureDao implements IDao<Voiture> {
    private final List<Voiture> data = new ArrayList<>();

    @Override
    public void create(Voiture object) throws ParkingException {
        if (object == null) {
            throw new ParkingException("Voiture ne peut pas être null");
        }
        // Check if vehicle with same matricule already exists
        for (Voiture v : data) {
            if (v.getMatricule() != null && v.getMatricule().equals(object.getMatricule())) {
                throw new ParkingException("Voiture avec matricule " + object.getMatricule() + " existe déjà");
            }
        }
        data.add(object);
    }

    @Override
    public List<Voiture> readAll() throws ParkingException {
        return new ArrayList<>(data);
    }

    @Override
    public Voiture readByMatricule(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }
        for (Voiture v : data) {
            if (v.getMatricule() != null && v.getMatricule().equals(matricule)) {
                return v;
            }
        }
        throw new ParkingException("Voiture non trouvée avec matricule: " + matricule);
    }

    @Override
    public void delete(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }
        for (int i = 0; i < data.size(); i++) {
            Voiture v = data.get(i);
            if (v.getMatricule() != null && v.getMatricule().equals(matricule)) {
                data.remove(i);
                return;
            }
        }
        throw new ParkingException("Voiture non trouvée avec matricule: " + matricule);
    }
}
