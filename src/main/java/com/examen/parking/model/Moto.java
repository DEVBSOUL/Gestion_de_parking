package com.examen.parking.model;

public class Moto extends Vehicule {
    public Moto(String matricule) {
        super(matricule);
    }

    // No-arg constructor for Hibernate
    protected Moto() {
        super();
    }

    @Override
    public String getType() {
        return "Moto";
    }
}
