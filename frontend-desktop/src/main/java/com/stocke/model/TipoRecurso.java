// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class TipoRecurso {
    private int idTipoRecurso;
    private String nombre;

    public TipoRecurso() {}
    public int getIdTipoRecurso() { return idTipoRecurso; }
    public void setIdTipoRecurso(int idTipoRecurso) { this.idTipoRecurso = idTipoRecurso; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}