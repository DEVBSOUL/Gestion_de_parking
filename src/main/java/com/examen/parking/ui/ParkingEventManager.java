package com.examen.parking.ui;

import com.examen.parking.model.ParkingTicket;
import java.util.*;
import java.time.LocalDateTime;

/**
 * Gestionnaire d'événements pour synchroniser tous les panneaux
 */
public class ParkingEventManager {
    private static ParkingEventManager instance;
    private List<ParkingEventObserver> observers = new ArrayList<>();
    private Map<String, ParkingTicket> ticketRegistry = new LinkedHashMap<>();

    private ParkingEventManager() {}

    public static ParkingEventManager getInstance() {
        if (instance == null) {
            instance = new ParkingEventManager();
        }
        return instance;
    }

    public void addObserver(ParkingEventObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ParkingEventObserver observer) {
        observers.remove(observer);
    }

    public void notifyVehicleEntered(String plate, String type) {
        for (ParkingEventObserver observer : observers) {
            observer.onVehicleEntered(plate, type);
        }
    }

    public void notifyVehicleExited(String plate) {
        for (ParkingEventObserver observer : observers) {
            observer.onVehicleExited(plate);
        }
    }

    public void notifyParkingUpdated() {
        for (ParkingEventObserver observer : observers) {
            observer.onParkingUpdated();
        }
    }

    // Ticket registry methods
    public void registerTicket(String plate, ParkingTicket ticket) {
        ticketRegistry.put(plate, ticket);
    }

    public ParkingTicket getTicket(String plate) {
        return ticketRegistry.get(plate);
    }

    public Map<String, ParkingTicket> getAllTickets() {
        return new LinkedHashMap<>(ticketRegistry);
    }

    public LocalDateTime getEntryTime(String plate) {
        ParkingTicket ticket = ticketRegistry.get(plate);
        return ticket != null ? ticket.getEntryTime() : null;
    }
}
