// Comentario de archivo: Capa de servicio que valida y coordina operaciones entre vistas/repositorios y modelos.
package com.stocke.service;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.stocke.model.Espacio;
import com.stocke.model.EspacioWebDTO;
import com.stocke.model.LoteWebDTO;
import com.stocke.model.RecursoInstancia;
import com.stocke.model.Sesion;
import com.stocke.repository.EspacioRepository;
import com.stocke.repository.RecursoInstanciaRepository;

public class EspacioService {
    private final EspacioRepository espacioRepo = new EspacioRepository();
    private final RecursoInstanciaRepository instanciaRepo = new RecursoInstanciaRepository();
    private final BitacoraService bitacoraService = new BitacoraService();
    private final com.stocke.repository.ConfiguracionRepository configRepo = new com.stocke.repository.ConfiguracionRepository();

// Validador de regla de negocio
    private boolean esRecursoPermitido(int idEspacio, int idRecursoMaestro) {
        List<com.stocke.model.RecursoMaestro> permitidos = espacioRepo.obtenerRecursosPermitidos(idEspacio);
        for (com.stocke.model.RecursoMaestro rm : permitidos) {
            if (rm.getIdRecursoMaestro() == idRecursoMaestro) {
                return true;
            }
        }
        return false;
    }

    // ELIMINACIÓN PERMANENTE DE UNIDADES FÍSICAS
    public boolean eliminarUnidadesFisicas(int idEspacio, int idRecursoMaestro, int cantidadAEliminar) {
        if (!verificarPermisoEscuela()) return false;

        List<Integer> idsExistentes = instanciaRepo.obtenerIdsFisicos(idEspacio, idRecursoMaestro);
        int totalActual = idsExistentes.size();

        if (totalActual == 0) {
            System.out.println("❌ ERROR: No hay recursos físicos de ese tipo en este espacio para eliminar.");
            return false;
        }
        if (cantidadAEliminar <= 0 || cantidadAEliminar > totalActual) {
            System.out.println("❌ ERROR MATEMÁTICO: Estás intentando eliminar " + cantidadAEliminar + " unidades, pero solo hay " + totalActual + " disponibles.");
            return false;
        }

        // Tomamos exactamente la cantidad de IDs que el usuario quiere destruir
        List<Integer> loteADestruir = idsExistentes.subList(0, cantidadAEliminar);

        if (instanciaRepo.eliminarLote(loteADestruir)) {
            System.out.println("✅ Baja definitiva exitosa: " + cantidadAEliminar + " unidades han sido purgadas del inventario.");
            bitacoraService.registrarMovimiento("Baja definitiva de lote físico (" + cantidadAEliminar + " uds de RM: " + idRecursoMaestro + ")", idEspacio, null);
            return true;
        } else {
            System.out.println("❌ ERROR CRÍTICO: Falló la eliminación masiva.");
            return false;
        }
    }

    // Verificación estricta de rol
    private boolean verificarPermisoEscuela() {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 2) {
            System.out.println("⛔ ACCESO DENEGADO: Esta acción requiere privilegios de Administrador de Escuela.");
            return false;
        }
        return true;
    }

    public int registrarEspacio(String nombre, int cupo, int idTipoEspacio) {
        if (!verificarPermisoEscuela()) return -1;
        
        if (nombre == null || nombre.trim().length() < 2) {
            System.out.println("❌ ERROR: El nombre del espacio es demasiado corto.");
            return -1;
        }
        if (cupo <= 0) {
            System.out.println("❌ ERROR: El cupo debe ser mayor a 0.");
            return -1;
        }

        Espacio e = new Espacio();
        e.setNombre(nombre.trim());
        e.setCupoAlumnos(cupo);
        e.setIdTipoEspacio(idTipoEspacio);
        e.setIdPlantel(Sesion.getUsuario().getIdPlantel()); // El plantel se extrae automáticamente de la sesión

        int idGenerado = espacioRepo.insertarYObtenerId(e);
        if (idGenerado > 0) {
            System.out.println("✅ Espacio '" + nombre + "' registrado con éxito (ID interno: " + idGenerado + ").");
            bitacoraService.registrarMovimiento("Alta de nuevo Espacio Físico: " + nombre, idGenerado, null);
        } else {
            System.out.println("❌ ERROR: No se pudo registrar el espacio en la base de datos.");
        }
        return idGenerado;
    }

    public boolean ingresarRecursosLote(int idEspacio, int idRecursoMaestro, int cantActivos, int cantInactivos, int cantBaja) {
        if (!verificarPermisoEscuela()) return false;
        
// 👇 ESTE ES EL NUEVO CANDADO DE SEGURIDAD 👇
        if (!esRecursoPermitido(idEspacio, idRecursoMaestro)) {
            System.out.println("⛔ ALERTA DE SEGURIDAD: Este recurso NO está autorizado para ingresar a este espacio.");
            System.out.println("   Dirígete al Módulo 1 para configurar los permisos del salón primero.");
            return false;
        }

        int total = cantActivos + cantInactivos + cantBaja;
        if (total <= 0) {
            System.out.println("⚠️ No se ingresó ninguna cantidad válida. Operación cancelada.");
            return false;
        }

        List<RecursoInstancia> lote = new ArrayList<>();
        
        // Delegamos la generación a un método privado para mantener el código limpio
        agregarAlLote(lote, idEspacio, idRecursoMaestro, 1, cantActivos); // 1 = Activo
        agregarAlLote(lote, idEspacio, idRecursoMaestro, 2, cantInactivos); // 2 = Inactivo
        agregarAlLote(lote, idEspacio, idRecursoMaestro, 3, cantBaja);      // 3 = Baja Administrativa

        boolean exito = instanciaRepo.insertarLote(lote);
        if (exito) {
            System.out.println("✅ Inserción masiva completada: " + total + " recursos asignados al espacio.");
            bitacoraService.registrarMovimiento("Asignación masiva de recursos (" + total + " uds)", idEspacio, null);
            return true;
        } else {
            System.out.println("❌ ERROR CRÍTICO: Falló la inserción del lote. Los cambios fueron revertidos (Rollback).");
            return false;
        }
    }

    private void agregarAlLote(List<RecursoInstancia> lote, int idEspacio, int idRecursoMaestro, int idEstado, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            RecursoInstancia r = new RecursoInstancia();
            r.setIdEspacio(idEspacio);
            r.setIdRecursoMaestro(idRecursoMaestro);
            r.setIdEstado(idEstado);
            
            // Lógica de Identificación Mixta: RM[ID_MAESTRO]-E[ID_ESPACIO]-[HASH_UNICO_8_CHARS]
            // Esto garantiza que no haya colisiones en la base de datos sin afectar el rendimiento.
            String hashCorto = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String numSerie = "RM" + idRecursoMaestro + "-E" + idEspacio + "-" + hashCorto;
            r.setNumSerie(numSerie);
            
            lote.add(r);
        }
    }

    public void listarEspacios() {
        if (!verificarPermisoLecturaMixto()) return;
        
        List<Espacio> lista = espacioRepo.obtenerPorPlantel(Sesion.getUsuario().getIdPlantel());
        if (lista.isEmpty()) {
            System.out.println("ℹ️ No hay espacios registrados en tu plantel actualmente.");
            return;
        }
        
        System.out.println("\n===================================================================");
        System.out.printf("%-5s | %-25s | %-20s | %-5s\n", "ID", "NOMBRE DEL ESPACIO", "TIPO", "CUPO");
        System.out.println("===================================================================");
        for (Espacio e : lista) {
            System.out.printf("%-5d | %-25s | %-20s | %-5d\n", 
                e.getIdEspacio(), e.getNombre(), e.getNombreTipo(), e.getCupoAlumnos());
        }
        System.out.println("===================================================================");
    }

    // Eliminar Espacio
    public boolean eliminarEspacio(int idEspacio) {
        if (!verificarPermisoEscuela()) return false;
        
        String res = espacioRepo.eliminar(idEspacio);
        if (res.equals("SUCCESS")) {
            System.out.println("✅ Espacio eliminado correctamente.");
            bitacoraService.registrarMovimiento("Baja de Espacio Físico (ID: " + idEspacio + ")", idEspacio, null);
            return true;
        } else if (res.equals("ERROR_FK_USO")) {
            System.out.println("⛔ AVISO DE SEGURIDAD: No puedes eliminar este espacio porque tiene recursos asignados.");
            System.out.println("   -> Debes realizar una transferencia de recursos o darlos de baja permanentemente primero.");
        } else {
            System.out.println("❌ ERROR: El espacio no existe o hubo un error en la BD.");
        }
        return false;
    }

    // Redefinir inventario de un recurso específico en un espacio
    public boolean redefinirEstadosInventario(int idEspacio, int idRecursoMaestro, int nuevosActivos, int nuevosInactivos, int nuevasBajas) {
        if (!verificarPermisoEscuela()) return false;

        List<Integer> idsExistentes = instanciaRepo.obtenerIdsFisicos(idEspacio, idRecursoMaestro);
        int totalActual = idsExistentes.size();
        int nuevoTotal = nuevosActivos + nuevosInactivos + nuevasBajas;

        if (totalActual == 0) {
            System.out.println("❌ ERROR: No hay recursos de ese tipo asignados a este espacio. Usa la opción de añadir nuevo recurso.");
            return false;
        }
        if (totalActual != nuevoTotal) {
            System.out.println("❌ ERROR MATEMÁTICO: Hay " + totalActual + " recursos registrados, pero tu redefinición suma " + nuevoTotal + ".");
            System.out.println("   -> Debes distribuir exactamente los " + totalActual + " recursos en los 3 estados.");
            return false;
        }

        // Dividimos los IDs físicos en 3 listas según las nuevas cantidades solicitadas
        List<Integer> paraActivos = idsExistentes.subList(0, nuevosActivos);
        List<Integer> paraInactivos = idsExistentes.subList(nuevosActivos, nuevosActivos + nuevosInactivos);
        List<Integer> paraBajas = idsExistentes.subList(nuevosActivos + nuevosInactivos, totalActual);

        // Actualizamos en la BD
        boolean e1 = instanciaRepo.actualizarEstadoLote(paraActivos, 1);
        boolean e2 = instanciaRepo.actualizarEstadoLote(paraInactivos, 2);
        boolean e3 = instanciaRepo.actualizarEstadoLote(paraBajas, 3);

        if (e1 && e2 && e3) {
            System.out.println("✅ Cantidades redefinidas correctamente para este recurso.");
            bitacoraService.registrarMovimiento("Actualización de estados operativos de inventario", idEspacio, null);
            return true;
        } else {
            System.out.println("❌ ERROR crítico al procesar los cambios.");
            return false;
        }
    }

    public void verDetalleYDisponibilidad(int idEspacio) {
        if (!verificarPermisoEscuela()) return;

        // Validamos si el espacio existe y traemos su cupo
        List<Espacio> todos = espacioRepo.obtenerPorPlantel(Sesion.getUsuario().getIdPlantel());
        Espacio espacioObjetivo = null;
        for (Espacio e : todos) {
            if (e.getIdEspacio() == idEspacio) {
                espacioObjetivo = e; break;
            }
        }
        
        if (espacioObjetivo == null) {
            System.out.println("❌ ERROR: El espacio no existe o no pertenece a tu plantel.");
            return;
        }

        List<com.stocke.model.DetalleInventario> inventario = instanciaRepo.obtenerDetalleAgrupadoPorEspacio(idEspacio);
        
        if (inventario.isEmpty()) {
            System.out.println("ℹ️ El espacio '" + espacioObjetivo.getNombre() + "' no tiene recursos registrados.");
            return;
        }

        double indiceCritico = configRepo.obtenerValor("INDICE_CRITICO");

        System.out.println("\n=========================================================================================");
        System.out.println(" 📊 DASHBOARD DE DISPONIBILIDAD: " + espacioObjetivo.getNombre().toUpperCase() + " (Cupo: " + espacioObjetivo.getCupoAlumnos() + ")");
        System.out.println("=========================================================================================");
        System.out.printf("%-25s | %-7s | %-7s | %-7s | %-7s | %-15s\n", "RECURSO", "ACTIVOS", "INACT.", "BAJAS", "ÍNDICE", "ESTADO");
        System.out.println("-----------------------------------------------------------------------------------------");

        for (com.stocke.model.DetalleInventario d : inventario) {
            double indiceCalculado;
            
            // FÓRMULA MATEMÁTICA
            if (d.esIndividual) {
                indiceCalculado = (double) d.activos / espacioObjetivo.getCupoAlumnos();
            } else {
                indiceCalculado = (double) d.activos / 1.0; 
                // Tope al 100% (1.0) para recursos grupales, la sobreabundancia no rompe la regla
                if (indiceCalculado > 1.0) indiceCalculado = 1.0; 
            }

            // SEMAFORIZACIÓN (Reglas de Negocio)
            String estadoColor;
            if (indiceCalculado < indiceCritico) {
                estadoColor = "🔴 CRÍTICO";
            } else if (indiceCalculado >= indiceCritico && d.inactivos > 0) {
                estadoColor = "🟡 ATENCIÓN"; // Índice bueno, pero hay daños
            } else {
                estadoColor = "🟢 ÓPTIMO";
            }

            String indiceStr = String.format("%.2f", indiceCalculado);

            System.out.printf("%-25s | %-7d | %-7d | %-7d | %-7s | %-15s\n", 
                d.nombreRecurso, d.activos, d.inactivos, d.bajas, indiceStr, estadoColor);
        }
        System.out.println("=========================================================================================");
        System.out.println("Referencia: Umbral Crítico configurado actualmente en " + indiceCritico);
    }

    // Mostrar la tabla de recursos autorizados
    public void listarRecursosPermitidos(int idEspacio) {
        if (!verificarPermisoLecturaMixto()) return;
        List<com.stocke.model.RecursoMaestro> permitidos = espacioRepo.obtenerRecursosPermitidos(idEspacio);
        if (permitidos.isEmpty()) {
            System.out.println("ℹ️ Este espacio no tiene categorías de recursos autorizadas aún.");
            return;
        }
        
        System.out.println("\n--- RECURSOS MAESTROS AUTORIZADOS PARA ESTE ESPACIO ---");
        System.out.printf("%-5s | %-25s | %-15s\n", "ID", "NOMBRE DEL RECURSO", "TIPO DE ASIGNACIÓN");
        System.out.println("---------------------------------------------------------");
        for (com.stocke.model.RecursoMaestro rm : permitidos) {
            String asig = rm.isEsIndividual() ? "Por Alumno" : "Grupal";
            System.out.printf("%-5d | %-25s | %-15s\n", rm.getIdRecursoMaestro(), rm.getNombre(), asig);
        }
    }

    // Ejecutar la revocación
    public void revocarPermiso(int idEspacio, int idRecursoMaestro) {
        if (espacioRepo.revocarRecurso(idEspacio, idRecursoMaestro)) {
            System.out.println("✅ Permiso revocado. Ya no se podrán agregar más unidades de este recurso a este espacio.");
            bitacoraService.registrarMovimiento("Revocación de permiso de recurso (Espacio: " + idEspacio + ", Recurso: " + idRecursoMaestro + ")", idEspacio, null);
        } else {
            System.out.println("❌ No se pudo revocar. Verifica que el ID sea correcto o que el recurso realmente estuviera asignado.");
        }
    }

    // La vista informativa que solicitaste (Permisos + Cantidades físicas)
    public void verInformacionInformativaEspacio(int idEspacio) {
        System.out.println("\n=======================================================");
        System.out.println("          INFORMACIÓN DETALLADA DEL ESPACIO");
        System.out.println("=======================================================");
        
        // 1. Mostramos qué tiene permitido
        listarRecursosPermitidos(idEspacio);

        // 2. Mostramos sus cantidades físicas operativas de forma eficiente
        System.out.println("\n--- ESTADO FÍSICO DEL INVENTARIO (CANTIDADES) ---");
        List<com.stocke.model.DetalleInventario> inventario = instanciaRepo.obtenerDetalleAgrupadoPorEspacio(idEspacio);
        
        if (inventario.isEmpty()) {
            System.out.println("ℹ️ No hay unidades físicas registradas en este espacio actualmente.");
        } else {
            System.out.printf("%-25s | %-7s | %-7s | %-7s | %-7s\n", "RECURSO", "ACTIVOS", "INACT.", "BAJAS", "TOTAL");
            System.out.println("-----------------------------------------------------------------------");
            for (com.stocke.model.DetalleInventario d : inventario) {
                int total = d.activos + d.inactivos + d.bajas;
                System.out.printf("%-25s | %-7d | %-7d | %-7d | %-7d\n", 
                    d.nombreRecurso, d.activos, d.inactivos, d.bajas, total);
            }
        }
        System.out.println("=======================================================\n");
    }

    // Método de validación temprana para UX
    public int obtenerTotalUnidadesFisicas(int idEspacio, int idRecursoMaestro) {
        List<Integer> idsExistentes = instanciaRepo.obtenerIdsFisicos(idEspacio, idRecursoMaestro);
        return idsExistentes.size();
    }

    // TRANSFERENCIA DE RECURSOS ENTRE ESPACIOS
    public boolean transferirInventario(int idOrigen, int idDestino, int idRecurso, int cantAct, int cantIna, int cantBaj) {
        if (!verificarPermisoEscuela()) return false;

        int totalMover = cantAct + cantIna + cantBaj;
        if (totalMover <= 0) {
            System.out.println("⚠️ ERROR: No ingresaste ninguna cantidad para transferir.");
            return false;
        }

        if (idOrigen == idDestino) {
            System.out.println("❌ ERROR LÓGICO: El espacio de origen y destino son el mismo.");
            return false;
        }

        // REGLA ESTRUCTURAL: Verificar que el destino permita recibir esto
        if (!esRecursoPermitido(idDestino, idRecurso)) {
            System.out.println("⛔ ALERTA DE SEGURIDAD: El Espacio Destino NO tiene autorizado albergar este tipo de recurso.");
            System.out.println("   -> Dirígete al Módulo 1 para autorizar el recurso en el destino primero.");
            return false;
        }

        // Verificar existencias exactas en el origen por estado
        List<Integer> idsActivos = instanciaRepo.obtenerIdsFisicosPorEstado(idOrigen, idRecurso, 1, cantAct);
        List<Integer> idsInactivos = instanciaRepo.obtenerIdsFisicosPorEstado(idOrigen, idRecurso, 2, cantIna);
        List<Integer> idsBajas = instanciaRepo.obtenerIdsFisicosPorEstado(idOrigen, idRecurso, 3, cantBaj);

        if (idsActivos.size() < cantAct || idsInactivos.size() < cantIna || idsBajas.size() < cantBaj) {
            System.out.println("❌ ERROR DE INVENTARIO: El espacio de origen no cuenta con las unidades suficientes en los estados especificados para realizar la transferencia.");
            return false;
        }

        // Unificar el lote a mover
        List<Integer> loteTransferencia = new ArrayList<>();
        loteTransferencia.addAll(idsActivos);
        loteTransferencia.addAll(idsInactivos);
        loteTransferencia.addAll(idsBajas);

        // Ejecutar el movimiento en la BD
        if (instanciaRepo.transferirLote(loteTransferencia, idDestino)) {
            System.out.println("✅ Transferencia Exitosa: " + totalMover + " unidades movidas al espacio ID: " + idDestino);
            bitacoraService.registrarMovimiento("Transferencia de Inventario (" + totalMover + " uds RM:" + idRecurso + ") de Espacio " + idOrigen + " a " + idDestino, idOrigen, idDestino);
            return true;
        } else {
            System.out.println("❌ ERROR CRÍTICO: Falló la reasignación en la base de datos.");
            return false;
        }
    }

    public void consultarDashboardRecurso(int idEspacio, int idRecursoMaestro) {
        if (!verificarPermisoEscuela()) return;

        // 1. Obtener cupo del espacio
        List<com.stocke.model.Espacio> todos = espacioRepo.obtenerPorPlantel(Sesion.getUsuario().getIdPlantel());
        com.stocke.model.Espacio espacio = null;
        for (com.stocke.model.Espacio e : todos) {
            if (e.getIdEspacio() == idEspacio) { espacio = e; break; }
        }

        if (espacio == null) {
            System.out.println("❌ ERROR: El espacio no existe."); return;
        }

        // 2. Obtener datos físicos del recurso
        com.stocke.model.DetalleInventario detalle = instanciaRepo.obtenerDetalleRecursoEnEspacio(idEspacio, idRecursoMaestro);
        if (detalle == null || (detalle.activos == 0 && detalle.inactivos == 0 && detalle.bajas == 0)) {
            System.out.println("ℹ️ No hay unidades físicas registradas de este recurso en el " + espacio.getNombre() + ".");
            return;
        }

        // 3. Lógica Matemática de Relación
        double indiceCritico = configRepo.obtenerValor("INDICE_CRITICO");
        double indiceCalculado;

        if (detalle.esIndividual) {
            indiceCalculado = (double) detalle.activos / espacio.getCupoAlumnos();
        } else {
            indiceCalculado = (double) detalle.activos / 1.0; 
            if (indiceCalculado > 1.0) indiceCalculado = 1.0; // Grupal: tope al 100%
        }

        // 4. Reglas de Semaforización
        String colorDashboard;
        String recomendacion;

        if (indiceCalculado < indiceCritico) {
            colorDashboard = "🔴 ESTADO CRÍTICO";
            recomendacion = "URGENTE: Faltan recursos funcionales para cubrir la capacidad (" + espacio.getCupoAlumnos() + " alumnos). Transfiere recursos o solicita compras.";
        } else if (indiceCalculado >= indiceCritico && detalle.inactivos > 0) {
            colorDashboard = "🟡 ESTADO DE ATENCIÓN";
            recomendacion = "PRECAUCIÓN: El índice es aceptable, pero existen unidades dañadas. Programa mantenimiento preventivo para evitar caer a estado crítico.";
        } else {
            colorDashboard = "🟢 ESTADO ÓPTIMO";
            recomendacion = "El recurso cubre la demanda de alumnos perfectamente y no presenta daños.";
        }

        // 5. Impresión Visual del Dashboard
        System.out.println("\n=========================================================================");
        System.out.println(" 📊 DASHBOARD DE DISPONIBILIDAD: " + detalle.nombreRecurso.toUpperCase());
        System.out.println(" 📍 UBICACIÓN: " + espacio.getNombre() + " | 👥 CUPO: " + espacio.getCupoAlumnos());
        System.out.println("=========================================================================");
        System.out.println(" ► Unidades Activas: " + detalle.activos);
        System.out.println(" ► Unidades Inactivas: " + detalle.inactivos);
        System.out.println(" ► Bajas Temporales: " + detalle.bajas);
        System.out.println("-------------------------------------------------------------------------");
        System.out.printf(" 📈 ÍNDICE DE RELACIÓN: %.2f (Umbral Crítico: %.2f)\n", indiceCalculado, indiceCritico);
        System.out.println(" 🚦 RESULTADO: " + colorDashboard);
        System.out.println(" 💡 ANÁLISIS: " + recomendacion);
        System.out.println("=========================================================================\n");
    }

    // EXPORTACIÓN DE REPORTE EN PDF
    public void exportarReporteInfraestructuraPdf(int idEspacio) {
        if (!verificarPermisoEscuela()) return;

        // 1. Obtener la información base del espacio
        List<com.stocke.model.Espacio> todos = espacioRepo.obtenerPorPlantel(Sesion.getUsuario().getIdPlantel());
        com.stocke.model.Espacio espacio = null;
        for (com.stocke.model.Espacio e : todos) {
            if (e.getIdEspacio() == idEspacio) { espacio = e; break; }
        }

        if (espacio == null) {
            System.out.println("❌ ERROR: El espacio no existe o no pertenece a tu plantel.");
            return;
        }

        // 2. Obtener la información del inventario físico
        List<com.stocke.model.DetalleInventario> inventario = instanciaRepo.obtenerDetalleAgrupadoPorEspacio(idEspacio);

        // 3. Generación del Documento PDF
        Document documento = new Document();
        String nombreArchivo = "Reporte_Infraestructura_Espacio_" + idEspacio + ".pdf";

        try {
            PdfWriter.getInstance(documento, new FileOutputStream(nombreArchivo));
            documento.open();

            // AQUÍ PUEDES MODIFICAR LOS ESTILOS Y ESTRUCTURA DEL PDF
            Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
            Font fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.GRAY);
            Font fuenteCabeceraTabla = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.WHITE);

            // Encabezado del documento
            Paragraph titulo = new Paragraph("REPORTE DE INFRAESTRUCTURA E INVENTARIO", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);
            documento.add(new Paragraph(" ")); // Salto de línea

            // Datos del Espacio
            documento.add(new Paragraph("Detalles del Espacio Físico", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK)));
            documento.add(new Paragraph("► Nombre: " + espacio.getNombre(), fuenteSubtitulo));
            documento.add(new Paragraph("► Tipo de Espacio: " + espacio.getNombreTipo(), fuenteSubtitulo));
            documento.add(new Paragraph("► Cupo de Alumnos: " + espacio.getCupoAlumnos(), fuenteSubtitulo));
            documento.add(new Paragraph("► Fecha de emisión: " + java.time.LocalDate.now().toString(), fuenteSubtitulo));
            documento.add(new Paragraph(" ")); 

            // Tabla de Inventario
            if (inventario.isEmpty()) {
                documento.add(new Paragraph("ℹ️ No hay registros de recursos físicos en este espacio."));
            } else {
                PdfPTable tabla = new PdfPTable(5); // 5 columnas
                tabla.setWidthPercentage(100);
                tabla.setSpacingBefore(10f);
                tabla.setWidths(new float[]{3f, 1.5f, 1.5f, 1.5f, 1.5f}); // Anchos relativos

                // Cabeceras de la tabla
                String[] cabeceras = {"Recurso Maestro", "Activos", "Inactivos", "Bajas", "Total"};
                for (String cabecera : cabeceras) {
                    PdfPCell celda = new PdfPCell(new Phrase(cabecera, fuenteCabeceraTabla));
                    celda.setBackgroundColor(new BaseColor(41, 128, 185)); // Azul corporativo
                    celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                    celda.setPadding(8f);
                    tabla.addCell(celda);
                }

                // Llenado de datos
                for (com.stocke.model.DetalleInventario d : inventario) {
                    int total = d.activos + d.inactivos + d.bajas;
                    tabla.addCell(new Phrase(d.nombreRecurso));
                    
                    PdfPCell cellAct = new PdfPCell(new Phrase(String.valueOf(d.activos)));
                    cellAct.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tabla.addCell(cellAct);
                    
                    PdfPCell cellIna = new PdfPCell(new Phrase(String.valueOf(d.inactivos)));
                    cellIna.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tabla.addCell(cellIna);
                    
                    PdfPCell cellBaj = new PdfPCell(new Phrase(String.valueOf(d.bajas)));
                    cellBaj.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tabla.addCell(cellBaj);
                    
                    PdfPCell cellTot = new PdfPCell(new Phrase(String.valueOf(total)));
                    cellTot.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tabla.addCell(cellTot);
                }
                documento.add(tabla);
            }

            documento.close();
            System.out.println("✅ ÉXITO: El reporte PDF se ha generado correctamente como '" + nombreArchivo + "' en la raíz de tu proyecto.");
            bitacoraService.registrarMovimiento("Exportación de Reporte PDF (Espacio ID: " + idEspacio + ")", idEspacio, null);

        } catch (Exception e) {
            System.out.println("❌ ERROR CRÍTICO: No se pudo generar el documento PDF. " + e.getMessage());
        }
    }

    // --- 1. NUEVOS PERMISOS MIXTOS ---
    private boolean verificarPermisoLecturaMixto() {
        if (!Sesion.estaLogueado() || (Sesion.getUsuario().getIdRol() != 1 && Sesion.getUsuario().getIdRol() != 2)) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }
        return true;
    }

    private boolean verificarPermisoSistema() {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO: Solo el Administrador del Sistema puede purgar datos de la base.");
            return false;
        }
        return true;
    }

    // --- 2. VALIDACIONES DE FLUJO ---
    public boolean tieneRecursosPermitidos(int idEspacio) {
        return !espacioRepo.obtenerRecursosPermitidos(idEspacio).isEmpty();
    }

    public int obtenerCantidadEnBaja(int idEspacio, int idRecursoMaestro) {
        if (!verificarPermisoLecturaMixto()) return -1;
        com.stocke.model.DetalleInventario d = instanciaRepo.obtenerDetalleRecursoEnEspacio(idEspacio, idRecursoMaestro);
        if (d == null) return 0;
        return d.bajas; // Retornamos únicamente la cantidad en estado 3
    }

    // --- 3. EJECUCIÓN DE LA BAJA PERMANENTE ---
    // --- 3. EJECUCIÓN DE LA LA BAJA PERMANENTE ---
    public boolean purgarBajasAdministrativas(int idEspacio, int idRecursoMaestro, int cantidadAPurgar) {
        if (!verificarPermisoSistema()) return false;

        int bajasActuales = obtenerCantidadEnBaja(idEspacio, idRecursoMaestro);
        
        if (cantidadAPurgar <= 0 || cantidadAPurgar > bajasActuales) {
            System.out.println("❌ ERROR: Cantidad inválida. Solo tienes " + bajasActuales + " unidades disponibles para purgar.");
            return false;
        }

        // Reutilizamos el método del Módulo 2 para aislar únicamente los IDs en estado 3 (Baja Administrativa)
        List<Integer> idsADestruir = instanciaRepo.obtenerIdsFisicosPorEstado(idEspacio, idRecursoMaestro, 3, cantidadAPurgar);
        
        if (instanciaRepo.eliminarLote(idsADestruir)) {
            System.out.println("✅ DESTRUCCIÓN COMPLETADA: " + cantidadAPurgar + " unidades han sido eliminadas de forma permanente.");
            
            // 👇 LOGICA DE BITÁCORA COMPLETADA CON TU MÉTODO EXISTENTE 👇
            bitacoraService.registrarMovimiento(
                "Purga permanente de " + cantidadAPurgar + " unidades del recurso maestro ID " + idRecursoMaestro, 
                idEspacio, 
                null
            );
            return true;
        }
        return false;
    }

    // --- NUEVO MÉTODO PARA EL MENÚ ---
    // Este método es el puente para que tu menú pueda obtener la lista sin tocar el repositorio
    public List<Espacio> obtenerTodosPorPlantel() {
        if (!verificarPermisoLecturaMixto()) {
            return new ArrayList<>(); // Retorna lista vacía si falla la seguridad
        }
        return espacioRepo.obtenerPorPlantel(Sesion.getUsuario().getIdPlantel());
    }

    // --- MÉTODO PUENTE PARA LA INTERFAZ DE AUDITORÍA ---
    public List<com.stocke.model.RecursoMaestro> obtenerRecursosPermitidosUI(int idEspacio) {
        if (!verificarPermisoLecturaMixto()) {
            return new ArrayList<>();
        }
        return espacioRepo.obtenerRecursosPermitidos(idEspacio);
    }

    // ... dentro de tu clase EspacioService.java ...

/**
 * Registra que un recurso maestro está autorizado para ser utilizado dentro de un espacio.
 */
public boolean asociarRecursoAEspacio(int idEspacio, int idRecursoMaestro) {
    // Aquí invocas a tu repositorio para insertar en la tabla intermedia de permisos
    // Ejemplo: INSERT IGNORE INTO espacio_recurso_permitido (idEspacio, idRecursoMaestro) VALUES (?, ?)
    String sql = "INSERT IGNORE INTO espacio_recurso_permitido (idEspacio, idRecursoMaestro) VALUES (?, ?)";
    
    try (java.sql.Connection con = com.stocke.config.DatabaseConnection.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idEspacio);
        ps.setInt(2, idRecursoMaestro);
        return ps.executeUpdate() > 0;
    } catch (java.sql.SQLException e) {
        System.out.println("❌ ERROR al asociar recurso permitido: " + e.getMessage());
        return false;
    }
}

/**
 * Elimina la autorización de un recurso en un espacio, validando estrictamente que 
 * no existan unidades físicas (instancias) registradas previamente.
 */
public boolean desasociarRecursoDEspacio(int idEspacio, int idRecursoMaestro) {
    // 1. VALIDACIÓN CRUCIAL: Verificar si hay unidades físicas en uso, dañadas o en baja en este espacio
    // Usamos el repositorio de instancias para contar cuántas filas existen con estos IDs
    String sqlContar = "SELECT COUNT(*) FROM recurso_instancia WHERE idEspacio = ? AND idRecursoMaestro = ?";
    
    try (java.sql.Connection con = com.stocke.config.DatabaseConnection.getConnection();
         java.sql.PreparedStatement psContar = con.prepareStatement(sqlContar)) {
        
        psContar.setInt(1, idEspacio);
        psContar.setInt(2, idRecursoMaestro);
        
        try (java.sql.ResultSet rs = psContar.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                // Bloqueo de seguridad: Existen unidades físicas vinculadas
                System.out.println("⛔ NEGADO: No se puede desasociar. El espacio cuenta con existencias físicas de este recurso.");
                return false; 
            }
        }
        
        // 2. Si la validación pasa (0 unidades físicas), procedemos a quitar la autorización estructural
        String sqlDelete = "DELETE FROM espacio_recurso_permitido WHERE idEspacio = ? AND idRecursoMaestro = ?";
        try (java.sql.PreparedStatement psDelete = con.prepareStatement(sqlDelete)) {
            psDelete.setInt(1, idEspacio);
            psDelete.setInt(2, idRecursoMaestro);
            return psDelete.executeUpdate() > 0;
        }
        
    } catch (java.sql.SQLException e) {
        System.out.println("❌ ERROR al desasociar recurso: " + e.getMessage());
        return false;
    }
}

// --- PUENTE PARA LA INTERFAZ DE INVENTARIO ---
    public List<com.stocke.model.DetalleInventario> obtenerInventarioFisicoUI(int idEspacio) {
        if (!verificarPermisoLecturaMixto()) {
            return new java.util.ArrayList<>();
        }
        return instanciaRepo.obtenerDetalleAgrupadoPorEspacio(idEspacio);
    }

    /**
     * Este es el puente para el Dashboard Web.
     * Lee los espacios del plantel y arma una lista limpia.
     */
    public List<EspacioWebDTO> obtenerDatosTelemetriaWeb() {
        if (!verificarPermisoLecturaMixto()) {
            return new ArrayList<>(); 
        }

        int idPlantelActual = Sesion.getUsuario().getIdPlantel();
        List<Espacio> espaciosRaw = espacioRepo.obtenerPorPlantel(idPlantelActual);
        List<EspacioWebDTO> listaWeb = new ArrayList<>();

        for (Espacio e : espaciosRaw) {
            EspacioWebDTO dto = new EspacioWebDTO(e.getIdEspacio(), e.getNombre(), e.getNombreTipo(), e.getCupoAlumnos());
            
            // Usamos el repositorio para obtener el inventario agrupado
            List<com.stocke.model.DetalleInventario> inventario = instanciaRepo.obtenerDetalleAgrupadoPorEspacio(e.getIdEspacio());
            
            for (com.stocke.model.DetalleInventario d : inventario) {
                // Sumamos funcionales (activos) y daños (inactivos)
                dto.agregarLote(new LoteWebDTO(d.nombreRecurso, d.activos, d.inactivos));
            }
            listaWeb.add(dto);
        }
        return listaWeb;
    }

    // Puente para que la interfaz gráfica cargue los ComboBox secundarios en cascada
    public List<com.stocke.model.RecursoMaestro> obtenerPermitidosPorTipoUI(int idEspacio, int idTipoRecurso) {
        if (!verificarPermisoLecturaMixto()) {
            return new ArrayList<>();
        }
        return espacioRepo.obtenerRecursosPermitidosPorTipo(idEspacio, idTipoRecurso);
    }
}