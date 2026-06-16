// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class RecursoInstancia {
    private int idInstancia;
    private String numSerie;
    private int idEstado;
    private int idRecursoMaestro;
    private int idEspacio;

    public RecursoInstancia() {}

    // Getters y Setters
    public int getIdInstancia() { return idInstancia; }
    public void setIdInstancia(int idInstancia) { this.idInstancia = idInstancia; }

    public String getNumSerie() { return numSerie; }
    public void setNumSerie(String numSerie) { this.numSerie = numSerie; }

    public int getIdEstado() { return idEstado; }
    public void setIdEstado(int idEstado) { this.idEstado = idEstado; }

    public int getIdRecursoMaestro() { return idRecursoMaestro; }
    public void setIdRecursoMaestro(int idRecursoMaestro) { this.idRecursoMaestro = idRecursoMaestro; }

    public int getIdEspacio() { return idEspacio; }
    public void setIdEspacio(int idEspacio) { this.idEspacio = idEspacio; }
}