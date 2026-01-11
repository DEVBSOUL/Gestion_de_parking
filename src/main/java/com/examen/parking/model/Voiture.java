package com.examen.parking.model;

public class Voiture extends Vehicule {
    public Voiture(String matricule) {
        super(matricule);
    }

    // No-arg constructor for Hibernate
    protected Voiture() {
        super();
    }

    @Override
    public String getType() {
        return "Voiture";
    }
}
