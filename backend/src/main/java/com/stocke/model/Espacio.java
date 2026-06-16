// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class Espacio {
    private int idEspacio;
    private String nombre;
    private int cupoAlumnos;
    private int idTipoEspacio;
    private int idPlantel;
    private String nombreTipo; // Atributo efímero para vistas

    public Espacio() {}

    // Getters y Setters
    public int getIdEspacio() { return idEspacio; }
    public void setIdEspacio(int idEspacio) { this.idEspacio = idEspacio; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getCupoAlumnos() { return cupoAlumnos; }
    public void setCupoAlumnos(int cupoAlumnos) { this.cupoAlumnos = cupoAlumnos; }

    public int getIdTipoEspacio() { return idTipoEspacio; }
    public void setIdTipoEspacio(int idTipoEspacio) { this.idTipoEspacio = idTipoEspacio; }

    public int getIdPlantel() { return idPlantel; }
    public void setIdPlantel(int idPlantel) { this.idPlantel = idPlantel; }

    public String getNombreTipo() { return nombreTipo; }
    public void setNombreTipo(String nombreTipo) { this.nombreTipo = nombreTipo; }
}