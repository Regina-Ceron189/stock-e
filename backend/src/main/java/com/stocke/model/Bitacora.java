// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

import java.sql.Timestamp;

public class Bitacora {
    private int idMovimiento;
    private String descripcionAccion;
    private Timestamp fechaHora;
    private Integer idUsuario;   // Quién hizo la acción
    private Integer idEspacio;   // Espacio afectado (puede ser null)
    private Integer idInstancia; // Recurso físico afectado (puede ser null)

    public Bitacora() {}

    public int getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(int idMovimiento) { this.idMovimiento = idMovimiento; }
    
    public String getDescripcionAccion() { return descripcionAccion; }
    public void setDescripcionAccion(String descripcionAccion) { this.descripcionAccion = descripcionAccion; }
    
    public Timestamp getFechaHora() { return fechaHora; }
    public void setFechaHora(Timestamp fechaHora) { this.fechaHora = fechaHora; }
    
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    
    public Integer getIdEspacio() { return idEspacio; }
    public void setIdEspacio(Integer idEspacio) { this.idEspacio = idEspacio; }
    
    public Integer getIdInstancia() { return idInstancia; }
    public void setIdInstancia(Integer idInstancia) { this.idInstancia = idInstancia; }
}