package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory implementation of ParkingDAO.
 * Stores parking tickets and space information in memory.
 */
public class ParkingDAOMemory implements ParkingDAO {
    private static final int TOTAL_CAPACITY = 100;
    
    private final Map<String, Long> tickets = new HashMap<>(); // matricule -> entryTime
    private final Map<String, Long> exitTimes = new HashMap<>(); // matricule -> exitTime

    @Override
    public String createTicket(String matricule, long entryTime) throws ParkingException {
        if (matricule == null || matricule.isEmpty()) {
            throw new ParkingException("Matricule ne peut pas être vide");
        }
        if (tickets.containsKey(matricule)) {
            throw new ParkingException("Ticket existe déjà pour: " + matricule);
        }
        if (tickets.size() >= TOTAL_CAPACITY) {
            throw new ParkingException("Parking plein");
        }
        
        tickets.put(matricule, entryTime);
        return "TICKET-" + matricule + "-" + System.nanoTime();
    }

    @Override
    public String getTicket(String matricule) throws ParkingException {
        if (!tickets.containsKey(matricule)) {
            throw new ParkingException("Pas de ticket pour: " + matricule);
        }
        long entryTime = tickets.get(matricule);
        return String.format("Ticket{matricule='%s', entryTime=%d}", matricule, entryTime);
    }

    @Override
    public long closeTicket(String matricule) throws ParkingException {
        if (!tickets.containsKey(matricule)) {
            throw new ParkingException("Ticket non trouvé: " + matricule);
        }
        
        long entryTime = tickets.remove(matricule);
        long exitTime = System.currentTimeMillis();
        exitTimes.put(matricule, exitTime);
        
        long durationMs = exitTime - entryTime;
        long durationMinutes = durationMs / (1000 * 60);
        
        return durationMinutes;
    }

    @Override
    public int getAvailableSpaces() throws ParkingException {
        return TOTAL_CAPACITY - tickets.size();
    }

    @Override
    public int getTotalCapacity() {
        return TOTAL_CAPACITY;
    }

    @Override
    public List<String> getAllTickets() throws ParkingException {
        List<String> result = new ArrayList<>();
        for (String matricule : tickets.keySet()) {
            result.add(getTicket(matricule));
        }
        return result;
    }
}
