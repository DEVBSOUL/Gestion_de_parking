package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import com.examen.parking.model.PlaceParking;
import java.util.ArrayList;
import java.util.List;

/*
Generate DAO for PlaceParking:
- implements IDao<PlaceParking>
- private List<PlaceParking> to store in-memory
- create(PlaceParking p): Add place, throw if numero already exists
- readAll(): Return all places
- readByMatricule(String matricule): Find place by numero (convert matricule to numero)
- delete(String matricule): Remove place by numero
- Use ParkingException for errors
*/

public class PlaceParkingDao implements IDao<PlaceParking> {
    private final List<PlaceParking> data = new ArrayList<>();

    @Override
    public void create(PlaceParking object) throws ParkingException {
        if (object == null) {
            throw new ParkingException("PlaceParking ne peut pas être null");
        }
        // Check if place with same numero already exists
        for (PlaceParking p : data) {
            if (p.getNumero() == object.getNumero()) {
                throw new ParkingException("PlaceParking avec numéro " + object.getNumero() + " existe déjà");
            }
        }
        data.add(object);
    }

    @Override
    public List<PlaceParking> readAll() throws ParkingException {
        return new ArrayList<>(data);
    }

    @Override
    public PlaceParking readByMatricule(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule (numéro) ne peut pas être null ou vide");
        }
        try {
            int numero = Integer.parseInt(matricule);
            for (PlaceParking p : data) {
                if (p.getNumero() == numero) {
                    return p;
                }
            }
            throw new ParkingException("PlaceParking non trouvée avec numéro: " + numero);
        } catch (NumberFormatException e) {
            throw new ParkingException("Numéro de place invalide: " + matricule);
        }
    }

    @Override
    public void delete(String matricule) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule (numéro) ne peut pas être null ou vide");
        }
        try {
            int numero = Integer.parseInt(matricule);
            for (int i = 0; i < data.size(); i++) {
                PlaceParking p = data.get(i);
                if (p.getNumero() == numero) {
                    data.remove(i);
                    return;
                }
            }
            throw new ParkingException("PlaceParking non trouvée avec numéro: " + numero);
        } catch (NumberFormatException e) {
            throw new ParkingException("Numéro de place invalide: " + matricule);
        }
    }
}
