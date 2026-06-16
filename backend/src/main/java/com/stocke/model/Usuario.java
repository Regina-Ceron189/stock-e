// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String correo;
    private String password;
    private int idPlantel;
    private int idRol;
    private String nombreRol;

    public Usuario() {}

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public int getIdPlantel() { return idPlantel; }
    public void setIdPlantel(int idPlantel) { this.idPlantel = idPlantel; }
    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }
    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }
}