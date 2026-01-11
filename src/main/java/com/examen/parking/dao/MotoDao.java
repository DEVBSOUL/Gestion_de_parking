package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.Moto;
import java.util.ArrayList;
import java.util.List;

/*
Generate DAO for Moto:
- implements IDao<Moto>
- private List<Moto> to store in-memory
- create(Moto m): Add vehicle, throw if already exists
- readAll(): Return all Motos
- readByMatricule(String matricule): Find by matricule, throw if not found
- delete(String matricule): Remove by matricule, throw if not found
- Use ParkingException for errors
*/

public class MotoDao implements IDao<Moto> {
    private final List<Moto> data = new ArrayList<>();

    @Override
    public void create(Moto object) throws ParkingException {
        if (object == null) {
            throw new ParkingException("Moto ne peut pas être null");
        }
        // Check if vehicle with same matricule already exists
        for (Moto m : data) {
            if (m.getMatricule() != null && m.getMatricule().equals(object.getMatricule())) {
                throw new ParkingException("Moto avec matricule " + object.getMatricule() + " existe déjà");
            }
        }
        data.add(object);
    }

    @Override
    public List<Moto> readAll() throws ParkingException {
        return new ArrayList<>(data);
    }

    @Override
    public Moto readByMatricule(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }
        for (Moto m : data) {
            if (m.getMatricule() != null && m.getMatricule().equals(matricule)) {
                return m;
            }
        }
        throw new ParkingException("Moto non trouvée avec matricule: " + matricule);
    }

    @Override
    public void delete(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être null ou vide");
        }
        for (int i = 0; i < data.size(); i++) {
            Moto m = data.get(i);
            if (m.getMatricule() != null && m.getMatricule().equals(matricule)) {
                data.remove(i);
                return;
            }
        }
        throw new ParkingException("Moto non trouvée avec matricule: " + matricule);
    }
}
