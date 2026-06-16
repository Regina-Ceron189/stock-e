// Comentario de archivo: Modelo de datos usado para transportar informacion entre capas de la aplicacion.
package com.stocke.model;

public class Sesion {
    private static Usuario usuarioActual = null;

    public static void iniciar(Usuario u) { usuarioActual = u; }
    public static void cerrar() { usuarioActual = null; }
    public static Usuario getUsuario() { return usuarioActual; }
    public static boolean estaLogueado() { return usuarioActual != null; }
}