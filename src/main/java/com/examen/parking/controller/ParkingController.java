package com.examen.parking.controller;

import com.examen.parking.model.Vehicule;
import com.examen.parking.exception.ParkingException;

/**
 * Controller interface for parking system operations.
 * Decouples UI from service layer.
 */
public interface ParkingController {
    void enterVehicle(Vehicule vehicule) throws ParkingException;
    void exitVehicle(String matricule) throws ParkingException;
    String getVehicleInfo(String matricule) throws ParkingException;
}
