package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import java.util.List;

/**
 * Data Access Object interface for parking operations.
 * Handles parking tickets and available spaces management.
 * 
 * Implementations can use memory, JDBC, Hibernate, etc.
 */
public interface ParkingDAO {
    
    /**
     * Create a new parking ticket (vehicle entry)
     * @param matricule vehicle plate number
     * @param entryTime entry timestamp
     * @return ticket ID
     * @throws ParkingException if operation fails
     */
    String createTicket(String matricule, long entryTime) throws ParkingException;
    
    /**
     * Retrieve ticket by matricule
     * @param matricule vehicle plate number
     * @return ticket information
     * @throws ParkingException if ticket not found
     */
    String getTicket(String matricule) throws ParkingException;
    
    /**
     * Close/exit a parking ticket
     * @param matricule vehicle plate number
     * @return duration in minutes
     * @throws ParkingException if ticket not found
     */
    long closeTicket(String matricule) throws ParkingException;
    
    /**
     * Get total number of available parking spaces
     * @return count of available spaces
     */
    int getAvailableSpaces() throws ParkingException;
    
    /**
     * Get total capacity of parking
     * @return capacity
     */
    int getTotalCapacity();
    
    /**
     * List all active tickets
     * @return list of ticket information
     */
    List<String> getAllTickets() throws ParkingException;
}
