package com.examen.parking.model;

import java.sql.Timestamp;

public abstract class Vehicule {
    protected String matricule;
    protected Timestamp dateEntree;
    protected Timestamp dateSortie;

    public Vehicule(String matricule) {
        this.matricule = matricule;
    }

    // Constructor for Hibernate (no-arg required)
    protected Vehicule() {
    }

    public abstract String getType();

    @Override
    public String toString() {
        return "Vehicule{" +
                "matricule='" + matricule + '\'' +
                ", type='" + getType() + '\'' +
                '}';
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public Timestamp getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(Timestamp dateEntree) {
        this.dateEntree = dateEntree;
    }

    public Timestamp getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(Timestamp dateSortie) {
        this.dateSortie = dateSortie;
    }
}
