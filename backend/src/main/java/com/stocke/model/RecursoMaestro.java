// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class RecursoMaestro {
    private int idRecursoMaestro;
    private String nombre;
    private String descripcion;
    private int idTipoRecurso; // ¡Nueva propiedad!
    private boolean esIndividual; // NUEVA PROPIEDAD AQUÍ

    public RecursoMaestro() {}

    public int getIdRecursoMaestro() { return idRecursoMaestro; }
    public void setIdRecursoMaestro(int idRecursoMaestro) { this.idRecursoMaestro = idRecursoMaestro; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getIdTipoRecurso() { return idTipoRecurso; }
    public void setIdTipoRecurso(int idTipoRecurso) { this.idTipoRecurso = idTipoRecurso; }
    public boolean isEsIndividual() { return esIndividual; }
    public void setEsIndividual(boolean esIndividual) { this.esIndividual = esIndividual; }
}