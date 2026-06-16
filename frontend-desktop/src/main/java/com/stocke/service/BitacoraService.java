// Comentario de archivo: Capa de servicio que valida y coordina operaciones entre vistas/repositorios y modelos.
package com.stocke.service;

import java.text.SimpleDateFormat;
import java.util.List;

import com.stocke.model.Bitacora;
import com.stocke.model.Sesion;
import com.stocke.repository.BitacoraRepository;

public class BitacoraService {
    private final BitacoraRepository bitacoraRepo = new BitacoraRepository();

    /**
     * Este método será llamado por OTROS servicios (UsuarioService, EspacioService, etc.)
     * cuando ocurra una acción crítica que deba guardarse.
     */
    public void registrarMovimiento(String descripcion, Integer idEspacioAfectado, Integer idInstanciaAfectada) {
        if (!Sesion.estaLogueado()) return; // Solo usuarios logueados generan registros

        Bitacora b = new Bitacora();
        b.setDescripcionAccion(descripcion);
        b.setIdUsuario(Sesion.getUsuario().getIdUsuario()); // Quien está logueado
        b.setIdEspacio(idEspacioAfectado);
        b.setIdInstancia(idInstanciaAfectada);

        bitacoraRepo.registrar(b);
    }

    /**
     * Este método es exclusivo para que el Administrador del Sistema audite.
     */
    /**
     * Muestra la auditoría filtrando por el rol del usuario que hizo la acción.
     */
    public void mostrarAuditoriaPorRol(int idRolBuscar, String nombreRolBusqueda) {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO: Solo el Administrador Maestro puede auditar el sistema.");
            return;
        }

        List<Bitacora> historial = bitacoraRepo.obtenerHistorialPorRol(idRolBuscar);
        
        if (historial.isEmpty()) {
            System.out.println("ℹ️ No hay movimientos registrados para: " + nombreRolBusqueda);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        System.out.println("\n==========================================================================================================");
        System.out.println("                     🛡️ AUDITORÍA DE MOVIMIENTOS - " + nombreRolBusqueda.toUpperCase());
        System.out.println("==========================================================================================================");
        System.out.printf("%-20s | %-10s | %-50s | %-15s\n", "FECHA Y HORA", "ID USR", "ACCIÓN REALIZADA", "AFECTACIONES");
        System.out.println("----------------------------------------------------------------------------------------------------------");
        
        for (Bitacora b : historial) {
            String fecha = sdf.format(b.getFechaHora());
            String accion = b.getDescripcionAccion();
            
            if (accion.length() > 47) accion = accion.substring(0, 47) + "...";
            
            String afectados = "";
            if (b.getIdEspacio() != null) afectados += "Espacio:" + b.getIdEspacio() + " ";
            if (b.getIdInstancia() != null) afectados += "Instancia:" + b.getIdInstancia();
            if (afectados.isEmpty()) afectados = "Global/Sistema";

            System.out.printf("%-20s | %-10d | %-50s | %-15s\n", fecha, b.getIdUsuario(), accion, afectados);
        }
        System.out.println("==========================================================================================================");
    }

    /**
     * Recupera el historial filtrado por rol para ser renderizado en la interfaz Swing.
     */
    public List<Bitacora> obtenerHistorialPorRolParaUI(int idRolBuscar) {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            return new java.util.ArrayList<>();
        }
        return bitacoraRepo.obtenerHistorialPorRol(idRolBuscar);
    }

    public String obtenerUltimoLog() {
    return bitacoraRepo.obtenerUltimoMovimiento();
}
}