package com.examen.parking.controller;

import com.examen.parking.dao.IDao;
import com.examen.parking.model.Vehicule;
import com.examen.parking.service.ParkingService;
import com.examen.parking.exception.ParkingException;

/**
 * Implementation of ParkingController.
 * Delegates operations to ParkingService.
 */
public class ParkingControllerImpl implements ParkingController {
    private final ParkingService service;

    public ParkingControllerImpl(IDao<Vehicule> dao) {
        this.service = new ParkingService(dao);
    }

    @Override
    public void enterVehicle(Vehicule vehicule) throws ParkingException {
        service.entrer(vehicule);
    }

    @Override
    public void exitVehicle(String matricule) throws ParkingException {
        service.sortir(matricule);
    }

    @Override
    public String getVehicleInfo(String matricule) throws ParkingException {
        Vehicule v = service.listerVehicules().stream()
            .filter(veh -> veh.getMatricule().equals(matricule))
            .findFirst()
            .orElseThrow(() -> new ParkingException("Véhicule non trouvé: " + matricule));
        return v.toString();
    }
}
