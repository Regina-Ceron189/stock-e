// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class Configuracion {
    private String clave;
    private double valor;

    public Configuracion() {}

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
}