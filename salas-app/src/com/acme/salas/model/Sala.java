package com.acme.salas.model;

public class Sala {

    public int id;
    public String nombre;
    public int capacidad;
    public int planta;
    public String equipamiento;

    public Sala(int id, String nombre, int capacidad, int planta, String equipamiento) {
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.planta = planta;
        this.equipamiento = equipamiento;
    }
}
