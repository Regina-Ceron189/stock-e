// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class TipoEspacio {
    private int idTipoEspacio;
    private String nombre;

    public TipoEspacio() {}

    public int getIdTipoEspacio() { return idTipoEspacio; }
    public void setIdTipoEspacio(int idTipoEspacio) { this.idTipoEspacio = idTipoEspacio; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}