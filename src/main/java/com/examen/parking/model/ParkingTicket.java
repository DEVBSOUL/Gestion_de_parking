package com.examen.parking.model;

import java.time.LocalDateTime;

public class ParkingTicket {
    private String ticketId;
    private String matricule;
    private String type;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;

    public ParkingTicket(String ticketId, String matricule, String type, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.matricule = matricule;
        this.type = type;
        this.entryTime = entryTime;
        this.exitTime = null;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public boolean isActive() {
        return exitTime == null;
    }

    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", matricule='" + matricule + '\'' +
                ", type='" + type + '\'' +
                ", entryTime=" + entryTime +
                ", exitTime=" + exitTime +
                '}';
    }
}
