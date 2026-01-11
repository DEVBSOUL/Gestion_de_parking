package com.examen.parking.ui;

/**
 * Observer pattern pour notifier les panneaux des changements
 */
public interface ParkingEventObserver {
    void onVehicleEntered(String plate, String type);
    void onVehicleExited(String plate);
    void onParkingUpdated();
}
