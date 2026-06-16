// Comentario de archivo: Capa de servicio que valida y coordina operaciones entre vistas/repositorios y modelos.
package com.stocke.service;

import com.stocke.model.Sesion;
import com.stocke.repository.ConfiguracionRepository;

public class ConfiguracionService {
    private final ConfiguracionRepository configRepo = new ConfiguracionRepository();
    private final BitacoraService bitacoraService = new BitacoraService(); // Instanciamos la bitácora

    public void mostrarParametros() {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) return;
        
        double indice = configRepo.obtenerValor("INDICE_CRITICO");
        System.out.println("\n==================================================");
        System.out.println("        ⚙️ PARÁMETROS GLOBALES DEL SISTEMA");
        System.out.println("==================================================");
        System.out.println("1. [INDICE_CRITICO] Umbral de estado crítico: " + indice + " (" + (indice * 100) + "%)");
        System.out.println("--------------------------------------------------");
    }

    public boolean actualizarIndiceCritico(double nuevoValor) {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }

        // Validación de reglas de negocio: el índice debe ser un porcentaje válido
        if (nuevoValor <= 0.0 || nuevoValor > 1.0) {
            System.out.println("❌ ERROR: El índice debe ser un decimal entre 0.01 y 1.00 (Ej. 0.5, 0.75).");
            return false;
        }

        double valorAnterior = configRepo.obtenerValor("INDICE_CRITICO");

        boolean exito = configRepo.actualizarValor("INDICE_CRITICO", nuevoValor);
        
        if (exito) {
            System.out.println("✅ Parámetro INDICE_CRITICO actualizado correctamente de " + valorAnterior + " a " + nuevoValor);
            
            // 👇 SE REGISTRA EN LA BITÁCORA AUTOMÁTICAMENTE 👇
            bitacoraService.registrarMovimiento("Cambio de INDICE_CRITICO de " + valorAnterior + " a " + nuevoValor, null, null);
            
            return true;
        } else {
            System.out.println("❌ ERROR al actualizar el parámetro en la base de datos.");
            return false;
        }
    }

    // 👇 NUEVO MÉTODO PARA QUE LA UI PUEDA LEER EL VALOR DE MYSQL 👇
    public double obtenerIndiceCriticoActual() {
        return configRepo.obtenerValor("INDICE_CRITICO");
    }
}