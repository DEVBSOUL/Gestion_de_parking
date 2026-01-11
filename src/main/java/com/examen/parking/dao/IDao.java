package com.examen.parking.dao;

import com.examen.parking.exception.ParkingException;
import java.util.List;

/*
Generic DAO interface for all entity types.
Defines CRUD operations:
- create(T object): Add object
- readAll(): Get all objects
- readByMatricule(String matricule): Search by matricule
- delete(String matricule): Remove by matricule
All operations throw ParkingException on error.
*/

public interface IDao<T> {
    void create(T object) throws ParkingException;
    List<T> readAll() throws ParkingException;
    T readByMatricule(String matricule) throws ParkingException;
    void delete(String matricule) throws ParkingException;
}
