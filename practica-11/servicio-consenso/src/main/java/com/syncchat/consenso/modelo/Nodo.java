package com.syncchat.consenso.modelo;

// Un nodo del sistema. Es la clase Proceso de la practica 10 con el atributo bizantino
public class Nodo {

    private final int id;
    private boolean activo = true;
    private boolean coordinador = false;
    private boolean bizantino = false;

    public Nodo(int id) {
        this.id = id;
    }

    public int getId() { return id; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public boolean isCoordinador() { return coordinador; }
    public void setCoordinador(boolean coordinador) { this.coordinador = coordinador; }
    public boolean isBizantino() { return bizantino; }
    public void setBizantino(boolean bizantino) { this.bizantino = bizantino; }
    public String getNombre() { return "N" + id; }
}
