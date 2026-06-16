// Comentario de archivo: Capa de servicio que valida y coordina operaciones entre vistas/repositorios y modelos.
package com.stocke.service;

import java.util.List;

import com.stocke.model.Sesion;
import com.stocke.model.TipoEspacio;
import com.stocke.repository.TipoEspacioRepository;

public class TipoEspacioService {
    private final TipoEspacioRepository tipoRepo = new TipoEspacioRepository();
    private final BitacoraService bitacoraService = new BitacoraService();

    // Permite letras, números, espacios y guiones (Ej: "Laboratorio 3D", "Aula-Taller")
    private static final String REGEX_TIPO = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ0-9\\s\\-]+$";

    private boolean tienePermisos() {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO: Solo el Administrador del Sistema puede gestionar este catálogo.");
            return false;
        }
        return true;
    }

    private boolean verificarPermisoLectura() {
        if (!Sesion.estaLogueado() || (Sesion.getUsuario().getIdRol() != 1 && Sesion.getUsuario().getIdRol() != 2)) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }
        return true;
    }

    public boolean registrarTipoEspacio(String nombre) {
        if (!tienePermisos()) return false;

        if (nombre == null || nombre.trim().length() < 2 || nombre.trim().length() > 50 || !nombre.trim().matches(REGEX_TIPO)) {
            System.out.println("❌ Error: El nombre debe tener entre 2 y 50 caracteres y no contener símbolos especiales.");
            return false;
        }

        TipoEspacio nuevo = new TipoEspacio();
        nuevo.setNombre(nombre.trim());

        String resultado = tipoRepo.insertar(nuevo);
        if (resultado.equals("SUCCESS")) {
            System.out.println("✅ Tipo de espacio registrado exitosamente.");
            return true;
        } else if (resultado.equals("ERROR_DUPLICADO")) {
            System.out.println("❌ ERROR: El tipo de espacio '" + nombre.trim() + "' ya existe en el catálogo.");
        } else {
            System.out.println("❌ ERROR: Problema de conexión con la base de datos.");
        }
        return false;
    }

    public List<TipoEspacio> listarTiposEspacio() {
       if (!verificarPermisoLectura()) return null;
        return tipoRepo.obtenerTodos();
    }

    public boolean modificarTipoEspacio(int id, String nuevoNombre) {
        if (!tienePermisos()) return false;

        TipoEspacio existente = tipoRepo.obtenerPorId(id);
        if (existente == null) {
            System.out.println("❌ ERROR: No se encontró ningún tipo de espacio con el ID: " + id);
            return false;
        }

        if (nuevoNombre == null || nuevoNombre.trim().length() < 2 || nuevoNombre.trim().length() > 50 || !nuevoNombre.trim().matches(REGEX_TIPO)) {
            System.out.println("❌ Error: El nuevo nombre debe tener entre 2 y 50 caracteres y no contener símbolos especiales.");
            return false;
        }

        TipoEspacio actualizado = new TipoEspacio();
        actualizado.setIdTipoEspacio(id);
        actualizado.setNombre(nuevoNombre.trim());

        String resultado = tipoRepo.actualizar(actualizado);
        if (resultado.equals("SUCCESS")) {
            System.out.println("✅ Tipo de espacio actualizado correctamente.");
            return true;
        } else if (resultado.equals("ERROR_DUPLICADO")) {
            System.out.println("❌ ERROR: Ya existe un tipo de espacio con el nombre '" + nuevoNombre.trim() + "'.");
        } else {
            System.out.println("❌ ERROR: No se pudieron guardar los cambios.");
        }
        return false;
    }

    public boolean eliminarTipoEspacio(int id) {
    if (!tienePermisos()) return false;

    String res = tipoRepo.eliminar(id); // O como se llame tu instancia del repositorio
    if (res.equals("SUCCESS")) {
        System.out.println("✅ Tipo de Espacio eliminado exitosamente.");
        
        // 👇 LA INSTRUCCIÓN DE AUDITORÍA 👇
        bitacoraService.registrarMovimiento("Baja de categoría de Espacio (ID: " + id + ")", null, null);
        
        return true;
    } else if (res.equals("ERROR_FK_USO")) {
        System.out.println("⛔ ERROR: No puedes eliminar este Tipo de Espacio porque hay salones físicos vinculados a él.");
    } else {
        System.out.println("❌ ERROR: ID no encontrado.");
    }
    return false;
}
}