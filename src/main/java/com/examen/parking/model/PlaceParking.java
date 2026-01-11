package com.examen.parking.model;

public class PlaceParking {
    private int numero;
    private Vehicule vehicule;

    public PlaceParking(int numero) {
        this.numero = numero;
        this.vehicule = null;
    }

    public boolean estLibre() {
        return vehicule == null;
    }

    public void stationner(Vehicule v) {
        this.vehicule = v;
    }

    public void liberer() {
        this.vehicule = null;
    }

    @Override
    public String toString() {
        return "PlaceParking{" +
                "numero=" + numero +
                ", vehicule=" + vehicule +
                '}';
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }
}
