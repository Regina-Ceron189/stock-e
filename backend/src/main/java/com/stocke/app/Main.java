// Comentario de archivo: Punto de entrada de consola para probar los servicios del backend.
package com.stocke.app;

import java.util.List;
import java.util.Scanner;

import com.stocke.model.RecursoMaestro;
import com.stocke.model.Sesion;
import com.stocke.model.TipoEspacio;
import com.stocke.model.TipoRecurso;
import com.stocke.model.Usuario;
import com.stocke.repository.EspacioRepository; // NUEVO IMPORT PARA REGLAS DE NEGOCIO
import com.stocke.service.BitacoraService;
import com.stocke.service.CatalogoRecursoService;
import com.stocke.service.ConfiguracionService;
import com.stocke.service.EspacioService;
import com.stocke.service.TipoEspacioService;
import com.stocke.service.UsuarioService;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UsuarioService usuarioService = new UsuarioService();
        EspacioService espacioService = new EspacioService();

        while (true) {
            System.out.println("\n--- STOCK-E: INICIO DE SESIÓN ---");
            System.out.print("Correo: ");
            String correo = sc.nextLine();
            System.out.print("Password: ");
            String pass = sc.nextLine();

            if (usuarioService.iniciarSesion(correo, pass)) {
                System.out.println("✅ ¡Bienvenido, " + Sesion.getUsuario().getNombre() + "!");
                if (Sesion.getUsuario().getIdRol() == 1) {
                    menuAdminSistema(sc, usuarioService, espacioService);
                } else if (Sesion.getUsuario().getIdRol() == 2) {
                    menuAdminEscuela(sc, usuarioService);
                } else {
                    System.out.println("Opción Inválida, intente de nuevo");
                    usuarioService.cerrarSesion();
                }
            }
        }
    }

    // =========================================================================
    //                      MENÚS DEL ADMINISTRADOR DEL SISTEMA
    // =========================================================================

    private static void menuAdminSistema(Scanner sc, UsuarioService usuarioService, EspacioService espacioService) {
        TipoEspacioService tipoEspacioService = new TipoEspacioService();
        CatalogoRecursoService recursoService = new CatalogoRecursoService();
        BitacoraService bitacoraService = new BitacoraService(); 
        ConfiguracionService configService = new ConfiguracionService();

        while (Sesion.estaLogueado()) {
            System.out.println("\n--- PANEL DE CONTROL GLOBAL ---");
            System.out.println("1. Gestionar Cuentas de Usuario (CRUD)");
            System.out.println("2. Gestionar Catálogo de Tipos de Espacio");
            System.out.println("3. Gestionar Catálogo de Recursos Maestros");
            System.out.println("4. Auditar Bitácora de Movimientos"); 
            System.out.println("5. Configurar Parámetros Globales");
            System.out.println("6. Aplicar Baja Permanente (Purga de Inventario)"); // NUEVA OPCIÓN 
            System.out.println("0. Cerrar sesión");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) {
                usuarioService.cerrarSesion();
            } else if (op.equals("1")) {
                submenuGestionUsuarios(sc, usuarioService);
            } else if (op.equals("2")) {
                submenuGestionTiposEspacio(sc, tipoEspacioService);
            } else if (op.equals("3")) {
                submenuGestionRecursos(sc, recursoService);
            } else if (op.equals("4")) {
                System.out.println("\n--- FILTRO DE AUDITORÍA ---");
                System.out.println("1. Movimientos de Administradores del Sistema (Estructurales/Globales)");
                System.out.println("2. Movimientos de Administradores de Escuela (Operativos/Inventario)");
                System.out.print("Seleccione el rol a auditar: ");
                String subOp = sc.nextLine();

                if (subOp.equals("1")) {
                    bitacoraService.mostrarAuditoriaPorRol(1, "Administradores del Sistema");
                } else if (subOp.equals("2")) {
                    bitacoraService.mostrarAuditoriaPorRol(2, "Administradores de Escuela");
                } else {
                    System.out.println("⚠️ Opción de filtro inválida. Cancelando auditoría.");
                }
            } else if (op.equals("5")) {
                submenuConfiguracion(sc, configService); 
            } else if (op.equals("6")) {
                flujoBajaPermanente(sc, espacioService); // LLAMADA AL FLUJO
            }else {
                System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    private static void flujoBajaPermanente(Scanner sc, EspacioService espacioService) {
        System.out.println("\n--- 🗑️ PURGA DEFINITIVA DE INVENTARIO ---");
        espacioService.listarEspacios();
        System.out.print("\nIngresa el ID del Espacio para revisar sus bajas: ");
        int idEspacio;
        try { 
            idEspacio = Integer.parseInt(sc.nextLine()); 
        } catch (NumberFormatException e) { 
            System.out.println("❌ ID inválido. Cancelando operación."); return; 
        }

        // Retorno automático si no hay reglas de recursos
        if (!espacioService.tieneRecursosPermitidos(idEspacio)) {
            System.out.println("ℹ️ AVISO: Este espacio no tiene recursos asignados en su estructura. Regresando al menú...");
            return;
        }

        System.out.println("\n--- Recursos Asignados al Espacio ---");
        espacioService.listarRecursosPermitidos(idEspacio);

        System.out.print("\nIngresa el ID del Recurso para verificar sus bajas administrativas: ");
        int idRecurso;
        try { 
            idRecurso = Integer.parseInt(sc.nextLine()); 
        } catch (NumberFormatException e) { 
            System.out.println("❌ ID inválido. Cancelando operación."); return; 
        }

        // Obtenemos solo la cantidad de las bajas
        int bajas = espacioService.obtenerCantidadEnBaja(idEspacio, idRecurso);
        
        // Retorno automático si no hay unidades para purgar
        if (bajas == 0) {
            System.out.println("ℹ️ AVISO: No hay unidades en estado de 'Baja Administrativa' para este recurso. Regresando al menú...");
            return;
        }

        System.out.println("\n⚠️ ALERTA: Tienes " + bajas + " unidades de este recurso en Baja Administrativa.");
        System.out.print("Ingresa la cantidad exacta que deseas ELIMINAR PERMANENTEMENTE: ");
        int purga;
        try { 
            purga = Integer.parseInt(sc.nextLine()); 
        } catch (NumberFormatException e) { 
            System.out.println("❌ Cantidad inválida. Cancelando operación."); return; 
        }

        // CORRECCIÓN: Validaciones de UX y Lógica Temprana
        if (purga <= 0) {
            System.out.println("❌ ERROR: La cantidad a purgar debe ser mayor a 0. Regresando al menú...");
            return;
        }
        if (purga > bajas) {
            System.out.println("❌ ERROR: No puedes purgar " + purga + " unidades. Solo existen " + bajas + " en baja administrativa.");
            return;
        }

        System.out.print("Escribe 'CONFIRMAR' para ejecutar la purga de " + purga + " unidades en la base de datos: ");
        if (sc.nextLine().equals("CONFIRMAR")) {
            espacioService.purgarBajasAdministrativas(idEspacio, idRecurso, purga);
        } else {
            System.out.println("ℹ️ Operación cancelada por seguridad.");
        }
    }

    private static void submenuGestionRecursos(Scanner sc, CatalogoRecursoService service) {
        // ... (Este submenú se mantiene intacto, como pediste) ...
        while (Sesion.estaLogueado()) {
            System.out.println("\n--- CATÁLOGO MAESTRO DE RECURSOS ---");
            System.out.println("1. Registrar TIPO DE RECURSO (Categoría)");
            System.out.println("2. Listar TIPOS DE RECURSO");
            System.out.println("3. Modificar TIPO DE RECURSO");
            System.out.println("4. Eliminar TIPO DE RECURSO");
            System.out.println("5. Registrar RECURSO MAESTRO (Asignado a un Tipo)");
            System.out.println("6. Listar RECURSOS MAESTROS (Por Tipo)"); 
            System.out.println("7. Modificar RECURSO MAESTRO");
            System.out.println("8. Eliminar RECURSO MAESTRO");
            System.out.println("0. Volver al menú anterior");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            switch (op) {
                case "1":
                    System.out.print("Nombre del nuevo Tipo de Recurso (Ej. Electrónicos): ");
                    service.registrarTipoRecurso(sc.nextLine()); 
                    break;
                case "2":
                    List<TipoRecurso> tipos = service.listarTiposRecurso();
                    if (tipos != null && !tipos.isEmpty()) {
                        System.out.println("\n=================================");
                        System.out.printf("%-5s | %-20s\n", "ID", "TIPO DE RECURSO");
                        System.out.println("=================================");
                        for (TipoRecurso tr : tipos) {
                            System.out.printf("%-5d | %-20s\n", tr.getIdTipoRecurso(), tr.getNombre());
                        }
                        System.out.println("=================================");
                    } else if (tipos != null) System.out.println("ℹ️ No hay tipos registrados.");
                    break;
                case "3":
                    System.out.print("ID del Tipo de Recurso a modificar: ");
                    int idCatMod = Integer.parseInt(sc.nextLine());
                    System.out.print("Nuevo nombre: ");
                    service.modificarTipoRecurso(idCatMod, sc.nextLine()); 
                    break;
                case "4":
                    System.out.print("ID del Tipo de Recurso a eliminar: ");
                    service.eliminarTipoRecurso(Integer.parseInt(sc.nextLine()));
                    break;
                case "5":
                    System.out.print("Nombre del recurso (Ej. Computadora Dell): ");
                    String nomRec = sc.nextLine();
                    System.out.print("Descripción (Opcional): ");
                    String descRec = sc.nextLine();
                    System.out.print("ID del Tipo de Recurso al que pertenece: ");
                    int idCatPert = Integer.parseInt(sc.nextLine());
                    System.out.print("¿La asignación es INDIVIDUAL/Por Alumno (1) o GRUPAL/Por Espacio (0)?: ");
                    boolean esInd = sc.nextLine().equals("1");
                    service.registrarRecursoMaestro(nomRec, descRec, idCatPert, esInd);
                    break;
                case "6":
                    System.out.print("Ingrese el ID del Tipo de Recurso para ver sus elementos: ");
                    int idCatBuscar = Integer.parseInt(sc.nextLine());
                    List<RecursoMaestro> recursos = service.listarRecursosPorTipo(idCatBuscar);
                    if (recursos != null && !recursos.isEmpty()) {
                        System.out.println("\n==========================================================================");
                        System.out.printf("%-5s | %-30s | %-35s\n", "ID", "RECURSO MAESTRO", "DESCRIPCIÓN");
                        System.out.println("==========================================================================");
                        for (RecursoMaestro r : recursos) {
                            String d = (r.getDescripcion() == null || r.getDescripcion().isEmpty()) ? "N/A" : r.getDescripcion();
                            System.out.printf("%-5d | %-30s | %-35s\n", r.getIdRecursoMaestro(), r.getNombre(), d);
                        }
                        System.out.println("==========================================================================");
                    } else if (recursos != null) {
                        System.out.println("ℹ️ Esta categoría está vacía.");
                    }
                    break;
                case "7":
                    System.out.print("ID del recurso maestro a modificar: ");
                    int idRecMod = Integer.parseInt(sc.nextLine());
                    System.out.print("Nuevo nombre: ");
                    String nNomRec = sc.nextLine();
                    System.out.print("Nueva descripción: ");
                    String nDescRec = sc.nextLine();
                    System.out.print("Nuevo ID del Tipo de Recurso asignado: ");
                    int nIdCat = Integer.parseInt(sc.nextLine());
                    System.out.print("¿La asignación es INDIVIDUAL/Por Alumno (1) o GRUPAL/Por Espacio (0)?: ");
                    boolean nEsInd = sc.nextLine().equals("1");
                    service.modificarRecursoMaestro(idRecMod, nNomRec, nDescRec, nIdCat, nEsInd);
                    break;
                case "8":
                    System.out.print("ID del recurso maestro a eliminar: ");
                    service.eliminarRecursoMaestro(Integer.parseInt(sc.nextLine()));
                    break;
                default:
                    System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    private static void submenuGestionTiposEspacio(Scanner sc, TipoEspacioService tipoService) {
        // ... (Se mantiene intacto) ...
        while (Sesion.estaLogueado()) {
            System.out.println("\n--- CATÁLOGO: TIPOS DE ESPACIO ---");
            System.out.println("1. Registrar nuevo tipo de espacio (Ej. Laboratorio, Aula)");
            System.out.println("2. Ver lista de tipos de espacio");
            System.out.println("3. Modificar un tipo de espacio");
            System.out.println("4. Eliminar un tipo de espacio");
            System.out.println("0. Volver al menú anterior");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            switch (op) {
                case "1":
                    System.out.print("Nombre del tipo de espacio: ");
                    String nombre = sc.nextLine();
                    tipoService.registrarTipoEspacio(nombre);
                    break;
                case "2":
                    List<TipoEspacio> tipos = tipoService.listarTiposEspacio();
                    if (tipos != null && !tipos.isEmpty()) {
                        System.out.println("\n=================================");
                        System.out.printf("%-5s | %-20s\n", "ID", "TIPO DE ESPACIO");
                        System.out.println("=================================");
                        for (TipoEspacio te : tipos) {
                            System.out.printf("%-5d | %-20s\n", te.getIdTipoEspacio(), te.getNombre());
                        }
                        System.out.println("=================================");
                    } else if (tipos != null) {
                        System.out.println("ℹ️ El catálogo está vacío.");
                    }
                    break;
                case "3":
                    System.out.print("Ingrese el ID del tipo de espacio a modificar: ");
                    int idMod = -1;
                    try { idMod = Integer.parseInt(sc.nextLine()); } catch (Exception e) {
                        System.out.println("❌ Error: Debe ingresar un ID numérico.");
                        continue;
                    }
                    System.out.print("Nuevo nombre: ");
                    String nNombre = sc.nextLine();
                    tipoService.modificarTipoEspacio(idMod, nNombre);
                    break;
                case "4":
                    System.out.print("Ingrese el ID del tipo de espacio a eliminar: ");
                    int idDel = -1;
                    try { idDel = Integer.parseInt(sc.nextLine()); } catch (Exception e) {
                        System.out.println("❌ Error: Debe ingresar un ID numérico.");
                        continue;
                    }
                    tipoService.eliminarTipoEspacio(idDel);
                    break;
                default:
                    System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    private static void submenuGestionUsuarios(Scanner sc, UsuarioService usuarioService) {
        // ... (Se mantiene intacto) ...
        while (Sesion.estaLogueado()) {
            System.out.println("\n--- GESTIÓN DE CUENTAS DE USUARIO ---");
            System.out.println("1. Registrar nuevo usuario");
            System.out.println("2. Ver lista de usuarios");
            System.out.println("3. Modificar usuario");
            System.out.println("4. Eliminar usuario");
            System.out.println("5. Exportar PDF de Credenciales"); 
            System.out.println("0. Volver al menú anterior");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            switch (op) {
                case "1":
                    System.out.print("Nombre completo: ");
                    String nombre = sc.nextLine();
                    System.out.print("Correo: ");
                    String correo = sc.nextLine();
                    System.out.print("Contraseña segura: ");
                    String pass = sc.nextLine();
                    System.out.print("Rol (1=Sistema, 2=Escuela): ");
                    int rol = -1;
                    try { rol = Integer.parseInt(sc.nextLine()); } catch (Exception e) {}
                    usuarioService.registrarNuevoUsuario(nombre, correo, pass, rol);
                    break;
                case "2":
                    System.out.println("\n¿Cómo deseas ordenar la lista?");
                    System.out.println("1. Alfabéticamente Nombre (A-Z)");
                    System.out.println("2. Alfabéticamente Nombre (Z-A)");
                    System.out.println("3. Por tipo de Rol");
                    System.out.print("Selección: ");
                    int orden = 1;
                    try { orden = Integer.parseInt(sc.nextLine()); } catch (Exception e) {}
                    
                    List<Usuario> usuarios = usuarioService.listarUsuarios(orden);
                    if (usuarios != null && !usuarios.isEmpty()) {
                        System.out.println("\n==========================================================================");
                        System.out.printf("%-5s | %-25s | %-25s | %-15s\n", "ID", "NOMBRE", "CORREO", "ROL");
                        System.out.println("==========================================================================");
                        for (Usuario u : usuarios) {
                            String rolTxt = (u.getIdRol() == 1) ? "Admin Sistema" : "Admin Escuela";
                            System.out.printf("%-5d | %-25s | %-25s | %-15s\n", u.getIdUsuario(), u.getNombre(), u.getCorreo(), rolTxt);
                        }
                        System.out.println("==========================================================================");
                    } else if (usuarios != null) {
                        System.out.println("ℹ️ No hay usuarios registrados.");
                    }
                    break;
                case "3":
                    System.out.print("Ingrese el ID del usuario a modificar: ");
                    int idMod = -1;
                    try { idMod = Integer.parseInt(sc.nextLine()); } catch (Exception e) {
                        System.out.println("❌ Error: Debe ingresar un ID numérico.");
                        continue;
                    }
                    System.out.print("Nuevo Nombre completo: ");
                    String nNombre = sc.nextLine();
                    System.out.print("Nuevo Correo: ");
                    String nCorreo = sc.nextLine();
                    System.out.print("Nueva Contraseña segura: ");
                    String nPass = sc.nextLine();
                    System.out.print("Nuevo Rol (1=Sistema, 2=Escuela): ");
                    int nRol = -1;
                    try { nRol = Integer.parseInt(sc.nextLine()); } catch (Exception e) {}
                    
                    usuarioService.modificarUsuario(idMod, nNombre, nCorreo, nPass, nRol);
                    break;
                case "4":
                    System.out.print("Ingrese el ID del usuario a eliminar de forma permanente: ");
                    int idDel = -1;
                    try { idDel = Integer.parseInt(sc.nextLine()); } catch (Exception e) {
                        System.out.println("❌ Error: Debe ingresar un ID numérico.");
                        continue;
                    }
                    usuarioService.eliminarUsuario(idDel);
                    break;
                case "5":
                    System.out.print("Ingresa el ID del usuario para exportar sus credenciales: ");
                    try {
                        int id = Integer.parseInt(sc.nextLine());
                        usuarioService.exportarCredencialesPdf(id);
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ ERROR: El ID debe ser un número entero.");
                    }
                    break;
                default:
                    System.out.println("⚠️ Opción inválida.");
            }
        }
    }
    
    private static void submenuConfiguracion(Scanner sc, ConfiguracionService service) {
        // ... (Se mantiene intacto) ...
        while (Sesion.estaLogueado()) {
            service.mostrarParametros();
            System.out.println("¿Deseas modificar el Umbral Crítico?");
            System.out.println("1. Sí, cambiar valor");
            System.out.println("0. Volver al menú anterior");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;
            
            if (op.equals("1")) {
                System.out.print("Ingresa el nuevo valor decimal (ej. 0.5, 0.59, 0.8): ");
                try {
                    double nuevoValor = Double.parseDouble(sc.nextLine());
                    service.actualizarIndiceCritico(nuevoValor);
                } catch (NumberFormatException e) {
                    System.out.println("❌ ERROR: Debes ingresar un número válido usando punto decimal (Ej: 0.5).");
                }
            } else {
                System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    // =========================================================================
    //         NUEVOS MENÚS MODULARES DEL ADMINISTRADOR DE ESCUELA
    // =========================================================================

    private static void menuAdminEscuela(Scanner sc, UsuarioService usuarioService) {
        EspacioService espacioService = new EspacioService();
        CatalogoRecursoService recursoService = new CatalogoRecursoService(); 
        TipoEspacioService tipoEspacioService = new TipoEspacioService();

        while (Sesion.estaLogueado()) {
            System.out.println("\n=== PANEL DE CONTROL: ADMINISTRADOR DE ESCUELA ===");
            System.out.println("1. Módulo Estructural: Gestión de Espacios y Permisos");
            System.out.println("2. Módulo Operativo: Gestión Física de Inventario");
            System.out.println("3. Módulo Analítico: Dashboard de Disponibilidad"); // NUEVO
            // Nota: Aquí agregaremos en el futuro el Módulo 2 (Inventario Operativo)
            // y el Módulo 3 (Dashboard de Disponibilidad).
            System.out.println("0. Cerrar sesión");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) {
                usuarioService.cerrarSesion(); 
            } else if (op.equals("1")) {
                // Redirigimos al submenú enfocado únicamente en la estructura (Cascarón)
                moduloGestionEspacios(sc, espacioService, tipoEspacioService, recursoService);
            } else if (op.equals("2")) {
                moduloGestionInventario(sc, espacioService);
            } else if (op.equals("3")) {
                moduloDashboard(sc, espacioService); // LLAMADA AL NUEVO MÓDULO
            }else {
                System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    /**
     * FASE 1: CRUD Estructural.
     * Aquí solo creamos los salones y definimos QUÉ COSAS pueden entrar (Reglas de Negocio).
     */
    /**
     * FASE 1: CRUD Estructural.
     */
    private static void moduloGestionEspacios(Scanner sc, EspacioService espacioService, TipoEspacioService tipoEspacioService, CatalogoRecursoService recursoService) {
        while (true) {
            System.out.println("\n--- MÓDULO 1: GESTIÓN ESTRUCTURAL DE ESPACIOS ---");
            System.out.println("1. Crear nuevo Espacio y configurar Recursos Permitidos");
            System.out.println("2. Listar Espacios existentes");
            System.out.println("3. Eliminar un Espacio");
            System.out.println("4. Gestionar Recursos Permitidos de un Espacio Existente");
            System.out.println("0. Volver al menú principal");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            switch (op) {
                case "1":
                    crearEspacioConPermisos(sc, espacioService, tipoEspacioService, recursoService);
                    break;
                case "2":
                    espacioService.listarEspacios();
                    System.out.print("\n¿Deseas ver la información detallada de algún espacio? (S/N): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                        System.out.print("Ingresa el ID del Espacio: ");
                        try {
                            int idVer = Integer.parseInt(sc.nextLine());
                            espacioService.verInformacionInformativaEspacio(idVer);
                        } catch (NumberFormatException e) {
                            System.out.println("❌ ID inválido.");
                        }
                    }
                    break;
                case "3":
                    espacioService.listarEspacios();
                    System.out.print("\nIngresa el ID del Espacio a ELIMINAR permanentemente: ");
                    try {
                        int idEspDel = Integer.parseInt(sc.nextLine());
                        espacioService.eliminarEspacio(idEspDel);
                    } catch (NumberFormatException e) {
                        System.out.println("❌ ERROR: El ID debe ser numérico.");
                    }
                    break;
                case "4":
                    gestionarPermisosDeEspacioExistente(sc, espacioService, recursoService);
                    break;
                default:
                    System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    private static void gestionarPermisosDeEspacioExistente(Scanner sc, EspacioService espacioService, CatalogoRecursoService recursoService) {
        espacioService.listarEspacios();
        System.out.print("\nIngresa el ID del Espacio que deseas modificar: ");
        int idEspacio;
        try {
            idEspacio = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("❌ ERROR: ID inválido.");
            return;
        }

        com.stocke.repository.EspacioRepository espRepo = new com.stocke.repository.EspacioRepository();

        while (true) {
            System.out.println("\n--- CONFIGURACIÓN DE PERMISOS (ESPACIO ID: " + idEspacio + ") ---");
            System.out.println("1. Autorizar NUEVO Recurso Maestro en este espacio");
            System.out.println("2. Ver Recursos Actualmente Autorizados");
            System.out.println("3. Revocar/Eliminar un Recurso Autorizado");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            switch (op) {
                case "1":
                    asignarRecursoAEspacio(sc, idEspacio, recursoService, espRepo);
                    break;
                case "2":
                    espacioService.listarRecursosPermitidos(idEspacio);
                    break;
                case "3":
                    espacioService.listarRecursosPermitidos(idEspacio);
                    System.out.print("\nIngresa el ID del Recurso Maestro a revocar: ");
                    try {
                        int idRevocar = Integer.parseInt(sc.nextLine());
                        espacioService.revocarPermiso(idEspacio, idRevocar);
                    } catch (NumberFormatException e) {
                        System.out.println("❌ ERROR: ID inválido.");
                    }
                    break;
                default:
                    System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    /**
     * NUEVO: Lógica extraída para poder reutilizarla al crear o al modificar.
     */
    private static void asignarRecursoAEspacio(Scanner sc, int idEspacio, CatalogoRecursoService recursoService, EspacioRepository espRepo) {
        System.out.println("\n--- Categorías de Recursos ---");
        List<TipoRecurso> tiposRec = recursoService.listarTiposRecurso();
        if (tiposRec != null && !tiposRec.isEmpty()) {
            System.out.println("=================================");
            System.out.printf("%-5s | %-20s\n", "ID", "CATEGORÍA");
            System.out.println("=================================");
            for (TipoRecurso tr : tiposRec) {
                System.out.printf("%-5d | %-20s\n", tr.getIdTipoRecurso(), tr.getNombre());
            }
            System.out.println("=================================");
        } else {
            System.out.println("ℹ️ No hay categorías registradas.");
            return;
        }

        System.out.print("Ingresa el ID de la Categoría para ver sus opciones: ");
        try {
            int idCat = Integer.parseInt(sc.nextLine());
            
            System.out.println("\n--- Recursos Maestros Disponibles ---");
            List<RecursoMaestro> recursos = recursoService.listarRecursosPorTipo(idCat);
            if (recursos != null && !recursos.isEmpty()) {
                System.out.println("==========================================================================");
                System.out.printf("%-5s | %-30s | %-35s\n", "ID", "RECURSO MAESTRO", "DESCRIPCIÓN");
                System.out.println("==========================================================================");
                for (RecursoMaestro r : recursos) {
                    System.out.printf("%-5d | %-30s | %-35s\n", r.getIdRecursoMaestro(), r.getNombre(), r.getDescripcion());
                }
                System.out.println("==========================================================================");
            } else {
                System.out.println("ℹ️ Esta categoría está vacía o no existe.");
                return; 
            }

            System.out.print("Ingresa el ID del Recurso Maestro a autorizar: ");
            int idRecurso = Integer.parseInt(sc.nextLine());

            if (espRepo.autorizarRecursoEnEspacio(idEspacio, idRecurso)) {
                System.out.println("✅ Recurso añadido exitosamente a los permisos del espacio.");
            } else {
                System.out.println("⚠️ Error: No se pudo autorizar. Verifica que el ID exista o que no esté duplicado.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ ERROR: Entrada inválida. Debes ingresar números.");
        }
    }

    /**
     * Secuencia estricta: 
     * 1. Crea el salón visualizando los tipos de espacio.
     * 2. Asocia los permisos de qué recursos maestros pueden guardarse ahí.
     */
    private static void crearEspacioConPermisos(Scanner sc, EspacioService espacioService, TipoEspacioService tipoEspacioService, CatalogoRecursoService recursoService) {
        System.out.println("\n[PASO 1] DATOS DEL ESPACIO");
        System.out.print("Nombre del Espacio (Ej. Aula 101): ");
        String nombre = sc.nextLine();
        
        System.out.print("Cupo máximo de alumnos: ");
        int cupo;
        try { 
            cupo = Integer.parseInt(sc.nextLine()); 
        } catch (NumberFormatException e) { 
            System.out.println("❌ ERROR: El cupo debe ser un número entero. Abortando creación."); 
            return; 
        }

        System.out.println("\n--- Tipos de Espacio Disponibles ---");
        // CORRECCIÓN VISUAL: Obtenemos la lista de la BD y la iteramos para imprimirla
        List<TipoEspacio> tiposEsp = tipoEspacioService.listarTiposEspacio();
        if (tiposEsp != null && !tiposEsp.isEmpty()) {
            System.out.println("=================================");
            System.out.printf("%-5s | %-20s\n", "ID", "TIPO DE ESPACIO");
            System.out.println("=================================");
            for (TipoEspacio te : tiposEsp) {
                System.out.printf("%-5d | %-20s\n", te.getIdTipoEspacio(), te.getNombre());
            }
            System.out.println("=================================");
        } else {
            System.out.println("ℹ️ No hay tipos de espacio registrados.");
            return;
        }
        
        System.out.print("Ingresa el ID del Tipo de Espacio: ");
        int idTipo;
        try { 
            idTipo = Integer.parseInt(sc.nextLine()); 
        } catch (NumberFormatException e) { 
            System.out.println("❌ ERROR: ID inválido. Abortando creación."); 
            return; 
        }

        // REGISTRAMOS EL CASCARÓN
        int idEspacioCreado = espacioService.registrarEspacio(nombre, cupo, idTipo);
        
        if (idEspacioCreado <= 0) {
            System.out.println("❌ ERROR: Falló la creación del espacio en la base de datos.");
            return;
        }

        System.out.println("\n[PASO 2] CONFIGURACIÓN DE RECURSOS PERMITIDOS");
        System.out.println("El espacio fue creado, pero actualmente NO acepta ningún tipo de recurso.");
        
        // Instanciamos el repositorio para guardar las reglas en la tabla intermedia
        EspacioRepository espRepo = new EspacioRepository();

        while (true) {
            System.out.print("\n¿Deseas autorizar un recurso para este espacio? (S/N): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("S")) {
                System.out.println("✅ Configuración de espacio finalizada.");
                break;
            }

            System.out.println("\n--- Categorías de Recursos ---");
            // CORRECCIÓN VISUAL: Iteramos e imprimimos los Tipos de Recurso
            List<TipoRecurso> tiposRec = recursoService.listarTiposRecurso();
            if (tiposRec != null && !tiposRec.isEmpty()) {
                System.out.println("=================================");
                System.out.printf("%-5s | %-20s\n", "ID", "CATEGORÍA");
                System.out.println("=================================");
                for (TipoRecurso tr : tiposRec) {
                    System.out.printf("%-5d | %-20s\n", tr.getIdTipoRecurso(), tr.getNombre());
                }
                System.out.println("=================================");
            } else {
                System.out.println("ℹ️ No hay categorías registradas.");
                break;
            }

            System.out.print("Ingresa el ID de la Categoría para ver sus opciones: ");
            try {
                int idCat = Integer.parseInt(sc.nextLine());
                
                System.out.println("\n--- Recursos Maestros Disponibles en esta Categoría ---");
                // CORRECCIÓN VISUAL: Iteramos e imprimimos los Recursos Maestros
                List<RecursoMaestro> recursos = recursoService.listarRecursosPorTipo(idCat);
                if (recursos != null && !recursos.isEmpty()) {
                    System.out.println("==========================================================================");
                    System.out.printf("%-5s | %-30s | %-35s\n", "ID", "RECURSO MAESTRO", "DESCRIPCIÓN");
                    System.out.println("==========================================================================");
                    for (RecursoMaestro r : recursos) {
                        String d = (r.getDescripcion() == null || r.getDescripcion().isEmpty()) ? "N/A" : r.getDescripcion();
                        System.out.printf("%-5d | %-30s | %-35s\n", r.getIdRecursoMaestro(), r.getNombre(), d);
                    }
                    System.out.println("==========================================================================");
                } else {
                    System.out.println("ℹ️ Esta categoría está vacía o no existe.");
                    continue; // Vuelve a preguntar si desea autorizar otro recurso
                }

                System.out.print("Ingresa el ID del Recurso Maestro a autorizar en este salón: ");
                int idRecurso = Integer.parseInt(sc.nextLine());

                // GUARDAMOS LA REGLA EN LA TABLA INTERMEDIA (espacio_recurso_permitido)
                if (espRepo.autorizarRecursoEnEspacio(idEspacioCreado, idRecurso)) {
                    System.out.println("✅ Recurso autorizado para el espacio creado.");
                } else {
                    System.out.println("⚠️ No se pudo autorizar. Quizás ya estaba autorizado o el ID no existe.");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ ERROR: Entrada inválida. Intenta de nuevo.");
            }
        }
    }

    /**
     * FASE 2: Operaciones Físicas de Inventario.
     * Trabaja estrictamente sobre los espacios y permisos definidos en el Módulo 1.
     */
    /**
     * FASE 2: Operaciones Físicas de Inventario.
     * Trabaja estrictamente sobre los espacios y permisos definidos en el Módulo 1.
     */
    private static void moduloGestionInventario(Scanner sc, EspacioService espacioService) {
        while (true) {
            System.out.println("\n--- MÓDULO 2: GESTIÓN FÍSICA DE INVENTARIO ---");
            System.out.println("1. Ingresar NUEVO Lote de Recursos Físicos");
            System.out.println("2. Redefinir ESTADOS Operativos (Activo/Inactivo/Baja Administrativa)");
            System.out.println("3. TRANSFERIR Recursos hacia otro Espacio"); // NUEVA OPCIÓN
            System.out.println("4. Módulo de Reportes: Exportar Infraestructura (PDF)"); // NUEVA OPCIÓN
            System.out.println("0. Volver al menú principal");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            if (op.equals("1") || op.equals("2") || op.equals("3")) {
                espacioService.listarEspacios();
                System.out.print("\nIngresa el ID del Espacio ORIGEN para operar: ");
                int idEspacio;
                try { idEspacio = Integer.parseInt(sc.nextLine()); } 
                catch (NumberFormatException e) { System.out.println("❌ ERROR: ID inválido."); continue; }

                espacioService.verInformacionInformativaEspacio(idEspacio);

                System.out.print("Ingresa el ID del Recurso Maestro sobre el que deseas operar: ");
                int idRecurso;
                try { idRecurso = Integer.parseInt(sc.nextLine()); } 
                catch (NumberFormatException e) { System.out.println("❌ ERROR: ID inválido."); continue; }

                try {
                    if (op.equals("1")) {
                        System.out.println("\n--- AÑADIR NUEVAS UNIDADES FÍSICAS ---");
                        System.out.print("Cantidad de nuevas unidades ACTIVAS (Funcionales): ");
                        int act = Integer.parseInt(sc.nextLine());
                        System.out.print("Cantidad de nuevas unidades INACTIVAS (Daños/Reparación): ");
                        int ina = Integer.parseInt(sc.nextLine());
                        System.out.print("Cantidad de nuevas unidades en BAJA ADMINISTRATIVA (Suspendidas): ");
                        int baj = Integer.parseInt(sc.nextLine());
                        
                        espacioService.ingresarRecursosLote(idEspacio, idRecurso, act, ina, baj);
                        
                    } else if (op.equals("2")) {
                        int totalActual = espacioService.obtenerTotalUnidadesFisicas(idEspacio, idRecurso);
                        if (totalActual == 0) {
                            System.out.println("❌ ERROR: No hay unidades físicas para redefinir."); continue;
                        }

                        System.out.println("\n--- REDEFINICIÓN MATEMÁTICA DE ESTADOS ---");
                        System.out.println("⚠️ REGLA: La suma de los 3 estados debe dar exactamente tu total actual (" + totalActual + " uds).");
                        System.out.print("NUEVAS unidades ACTIVAS: ");
                        int nAct = Integer.parseInt(sc.nextLine());
                        System.out.print("NUEVAS unidades INACTIVAS: ");
                        int nIna = Integer.parseInt(sc.nextLine());
                        System.out.print("NUEVAS unidades en BAJA ADMINISTRATIVA: ");
                        int nBaj = Integer.parseInt(sc.nextLine());
                        
                        espacioService.redefinirEstadosInventario(idEspacio, idRecurso, nAct, nIna, nBaj);

                    } else if (op.equals("3")) {
                        // NUEVO FLUJO DE TRANSFERENCIA
                        int totalActual = espacioService.obtenerTotalUnidadesFisicas(idEspacio, idRecurso);
                        if (totalActual == 0) {
                            System.out.println("❌ ERROR: No hay unidades físicas en este espacio para transferir."); continue;
                        }

                        System.out.print("\nIngresa el ID del Espacio DESTINO que recibirá los recursos: ");
                        int idDestino = Integer.parseInt(sc.nextLine());

                        System.out.println("\n--- CANTIDADES A TRANSFERIR ---");
                        System.out.print("Unidades ACTIVAS a transferir: ");
                        int tAct = Integer.parseInt(sc.nextLine());
                        System.out.print("Unidades INACTIVAS a transferir: ");
                        int tIna = Integer.parseInt(sc.nextLine());
                        System.out.print("Unidades en BAJA ADMINISTRATIVA a transferir: ");
                        int tBaj = Integer.parseInt(sc.nextLine());

                        espacioService.transferirInventario(idEspacio, idDestino, idRecurso, tAct, tIna, tBaj);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("❌ ERROR: Debes ingresar números enteros. Operación cancelada.");
                }
            } else if (op.equals("4")) {
                // FLUJO DIRECTO DE EXPORTACIÓN
                System.out.println("\n--- MÓDULO 4: EXPORTACIÓN DE REPORTES ---");
                espacioService.listarEspacios();
                System.out.print("\nIngresa el ID del Espacio del cual deseas generar el reporte: ");
                try {
                    int idEspacio = Integer.parseInt(sc.nextLine());
                    espacioService.exportarReporteInfraestructuraPdf(idEspacio);
                } catch (NumberFormatException e) {
                    System.out.println("❌ ERROR: El ID debe ser un número entero.");
                }
            } else {
                System.out.println("⚠️ Opción inválida.");
            }
        }
    }

    /**
     * FASE 3: Dashboard y Analítica.
     * Evalúa el índice de disponibilidad considerando parámetros globales y estado físico.
     */
    private static void moduloDashboard(Scanner sc, EspacioService espacioService) {
        while (true) {
            System.out.println("\n--- MÓDULO 3: DASHBOARD ANALÍTICO ---");
            System.out.println("1. Consultar Índice de Disponibilidad (Por Recurso y Espacio)");
            System.out.println("0. Volver al menú principal");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            if (op.equals("0")) break;

            if (op.equals("1")) {
                // Paso 1: Elegir el Espacio
                espacioService.listarEspacios();
                System.out.print("\nIngresa el ID del Espacio a auditar: ");
                int idEspacio;
                try {
                    idEspacio = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("❌ ERROR: ID inválido.");
                    continue;
                }

                // Paso 2: Mostrar qué recursos tiene autorizados/físicos ese espacio
                System.out.println("\n--- Recursos Operativos en este Espacio ---");
                espacioService.listarRecursosPermitidos(idEspacio);
                System.out.print("\nIngresa el ID del Recurso Maestro que deseas analizar: ");
                
                int idRecurso;
                try {
                    idRecurso = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("❌ ERROR: ID inválido.");
                    continue;
                }

                // Paso 3: Lanzar el Dashboard Matemático
                espacioService.consultarDashboardRecurso(idEspacio, idRecurso);

            } else {
                System.out.println("⚠️ Opción inválida.");
            }
        }
    }
}