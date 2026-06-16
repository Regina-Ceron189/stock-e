// Comentario de archivo: Capa de servicio que valida y coordina operaciones entre vistas/repositorios y modelos.
package com.stocke.service;

import java.util.List;

import com.stocke.model.RecursoMaestro;
import com.stocke.model.Sesion;
import com.stocke.model.TipoRecurso;
import com.stocke.repository.RecursoMaestroRepository;
import com.stocke.repository.TipoRecursoRepository;

public class CatalogoRecursoService {
    private final TipoRecursoRepository tipoRepo = new TipoRecursoRepository();
    private final RecursoMaestroRepository recursoRepo = new RecursoMaestroRepository();
    private final BitacoraService bitacoraService = new BitacoraService();

    private static final String REGEX_VALIDO = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ0-9\\s\\-]+$";

    private boolean verificarPermiso() {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }
        return true;
    }

    // ==========================================
    // CRUDS: TIPO DE RECURSO
    // ==========================================
    
    // CAMBIO: Se retira el booleano
    public boolean registrarTipoRecurso(String nombre) {
        if (!verificarPermiso()) return false;
        if (nombre == null || nombre.trim().length() < 2 || nombre.trim().length() > 50 || !nombre.trim().matches(REGEX_VALIDO)) {
            System.out.println("❌ Error: Nombre de categoría inválido (2-50 caracteres, sin símbolos).");
            return false;
        }

        TipoRecurso tr = new TipoRecurso();
        tr.setNombre(nombre.trim());

        String res = tipoRepo.insertar(tr);
        if (res.equals("SUCCESS")) {
            System.out.println("✅ Tipo de Recurso registrado exitosamente.");
            return true;
        } else if (res.equals("ERROR_DUPLICADO")) {
            System.out.println("❌ ERROR: La categoría ya existe.");
        }
        return false;
    }

    public List<TipoRecurso> listarTiposRecurso() {
        if (!verificarPermisoLectura()) return null;
        return tipoRepo.obtenerTodos();
    }

    // CAMBIO: Se retira el booleano
    public boolean modificarTipoRecurso(int id, String nuevoNombre) {
        if (!verificarPermiso()) return false;
        if (nuevoNombre == null || nuevoNombre.trim().length() < 2 || nuevoNombre.trim().length() > 50 || !nuevoNombre.trim().matches(REGEX_VALIDO)) {
            System.out.println("❌ Error: Nombre de categoría inválido.");
            return false;
        }

        TipoRecurso tr = tipoRepo.obtenerPorId(id);
        if (tr == null) {
            System.out.println("❌ ERROR: ID de Tipo de Recurso no encontrado.");
            return false;
        }

        tr.setNombre(nuevoNombre.trim());
        
        String res = tipoRepo.actualizar(tr);
        if (res.equals("SUCCESS")) {
            System.out.println("✅ Tipo de Recurso actualizado.");
            return true;
        } else if (res.equals("ERROR_DUPLICADO")) {
            System.out.println("❌ ERROR: Ya existe otra categoría con ese nombre.");
        }
        return false;
    }

    public boolean eliminarTipoRecurso(int id) {
    if (!verificarPermiso()) return false;
    
    // Opcional pero recomendado: Obtener el nombre antes de borrarlo para la bitácora
    TipoRecurso tr = tipoRepo.obtenerPorId(id);
    String nombreCat = (tr != null) ? tr.getNombre() : "ID " + id;

    String res = tipoRepo.eliminar(id);
    if (res.equals("SUCCESS")) {
        System.out.println("✅ Tipo de Recurso eliminado.");
        
        // 👇 LA INSTRUCCIÓN DE AUDITORÍA 👇
        bitacoraService.registrarMovimiento("Baja de Tipo de Recurso: " + nombreCat, null, null);
        
        return true;
    } else if (res.equals("ERROR_FK_USO")) {
        System.out.println("⛔ ERROR: No puedes eliminar este Tipo de Recurso porque tiene recursos vinculados.");
    } else {
        System.out.println("❌ ERROR: ID no existe.");
    }
    return false;
}

    // ==========================================
    // CRUDS: RECURSO MAESTRO
    // ==========================================
    
    // CAMBIO: Recibe el booleano esIndividual
    public boolean registrarRecursoMaestro(String nombre, String descripcion, int idTipoRecurso, boolean esIndividual) {
        if (!verificarPermiso()) return false;
        if (nombre == null || nombre.trim().length() < 2 || nombre.trim().length() > 100 || !nombre.trim().matches(REGEX_VALIDO)) {
             System.out.println("❌ Error: Nombre de recurso inválido (2-100 caracteres).");
             return false;
        }
        if (descripcion != null && descripcion.trim().length() > 255) {
            System.out.println("❌ Error: La descripción excede 255 caracteres.");
            return false;
        }
        if (tipoRepo.obtenerPorId(idTipoRecurso) == null) {
            System.out.println("❌ ERROR: El ID de Tipo de Recurso no existe.");
            return false;
        }

        RecursoMaestro r = new RecursoMaestro();
        r.setNombre(nombre.trim());
        r.setDescripcion(descripcion != null ? descripcion.trim() : "");
        r.setIdTipoRecurso(idTipoRecurso);
        r.setEsIndividual(esIndividual); // Guardar la clasificación matemática

        String res = recursoRepo.insertar(r);
        if (res.equals("SUCCESS")) {
            System.out.println("✅ Recurso Maestro registrado.");
            return true;
        } else if (res.equals("ERROR_DUPLICADO")) {
            System.out.println("❌ ERROR: Ya existe un recurso con ese nombre.");
        }
        return false;
    }

    public List<RecursoMaestro> listarRecursosPorTipo(int idTipo) {
        if (!verificarPermisoLectura()) return null;
        if (tipoRepo.obtenerPorId(idTipo) == null) {
            System.out.println("❌ ERROR: La categoría ingresada no existe.");
            return null;
        }
        return recursoRepo.obtenerPorTipo(idTipo);
    }

    // CAMBIO: Recibe el booleano esIndividual
    public boolean modificarRecursoMaestro(int idRecurso, String nuevoNombre, String nuevaDesc, int nuevoIdTipo, boolean esIndividual) {
        if (!verificarPermiso()) return false;
        if (nuevoNombre == null || nuevoNombre.trim().length() < 2 || nuevoNombre.trim().length() > 100 || !nuevoNombre.trim().matches(REGEX_VALIDO)) {
            System.out.println("❌ Error: Nombre inválido.");
            return false;
        }
        if (recursoRepo.obtenerPorId(idRecurso) == null) {
            System.out.println("❌ ERROR: ID de recurso maestro inexistente.");
            return false;
        }
        if (tipoRepo.obtenerPorId(nuevoIdTipo) == null) {
            System.out.println("❌ ERROR: ID de Tipo de Recurso destino inexistente.");
            return false;
        }

        RecursoMaestro r = new RecursoMaestro();
        r.setIdRecursoMaestro(idRecurso);
        r.setNombre(nuevoNombre.trim());
        r.setDescripcion(nuevaDesc != null ? nuevaDesc.trim() : "");
        r.setIdTipoRecurso(nuevoIdTipo);
        r.setEsIndividual(esIndividual); // Actualizar la clasificación matemática

        String res = recursoRepo.actualizar(r);
        if (res.equals("SUCCESS")) {
            System.out.println("✅ Recurso modificado.");
            return true;
        } else if (res.equals("ERROR_DUPLICADO")) {
            System.out.println("❌ ERROR: Nombre duplicado.");
        }
        return false;
    }

    public boolean eliminarRecursoMaestro(int id) {
        if (!verificarPermiso()) return false;
        String res = recursoRepo.eliminar(id);
        if (res.equals("SUCCESS")) {
            System.out.println("✅ Recurso eliminado.");
            return true;
        } else if (res.equals("ERROR_FK_USO")) {
            System.out.println("⛔ ERROR: Este recurso ya tiene instancias físicas registradas en planteles.");
        } else {
            System.out.println("❌ ERROR: ID no encontrado.");
        }
        return false;
    }

    private boolean verificarPermisoLectura() {
        if (!Sesion.estaLogueado() || (Sesion.getUsuario().getIdRol() != 1 && Sesion.getUsuario().getIdRol() != 2)) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }
        return true;
    }

    public List<RecursoMaestro> listarTodosMaestros() {
        if (!verificarPermisoLectura()) return null;
        // Asumiendo que tu RecursoMaestroRepository tiene un método obtenerTodos()
        return recursoRepo.obtenerTodos(); 
    }

    public int obtenerTotalRecursos() {
    return recursoRepo.contarTotalRecursos(); // Llama al método que creamos en el Repository
}
}