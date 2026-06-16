// Comentario de archivo: Capa de servicio que valida y coordina operaciones entre vistas/repositorios y modelos.
package com.stocke.service;

import java.io.FileOutputStream;
import java.util.List;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.stocke.model.Sesion;
import com.stocke.model.Usuario;
import com.stocke.repository.UsuarioRepository;

public class UsuarioService {
    private final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private final BitacoraService bitacoraService = new BitacoraService();

    private static final String REGEX_NOMBRE = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$";
    private static final String REGEX_CORREO = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
    private static final String REGEX_PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,12}$";

    public boolean iniciarSesion(String correo, String password) {
        if (correo == null || password == null || correo.trim().isEmpty() || password.trim().isEmpty()) {
            System.out.println("❌ Los campos no pueden estar vacíos.");
            return false;
        }
        Usuario usuarioLogueado = usuarioRepo.autenticar(correo.trim(), password);
        if (usuarioLogueado != null) {
            Sesion.iniciar(usuarioLogueado);
            return true;
        }
        System.out.println("❌ Credenciales incorrectas o el usuario no existe.");
        return false;
    }

    // Método exclusivo para la API Web: Retorna el objeto Usuario completo si es válido
    public Usuario obtenerUsuarioParaWeb(String correo, String password) {
        if (correo == null || password == null || correo.trim().isEmpty() || password.trim().isEmpty()) {
            return null;
        }
        // Va directo al repositorio a buscar el objeto Usuario completo
        return usuarioRepo.autenticar(correo.trim(), password);
    }

    public void cerrarSesion() { Sesion.cerrar(); }

    private boolean validarCampos(String nombre, String correo, String password, int idRol) {
        // Límite de 2 a 100 caracteres para el nombre
        if (nombre == null || nombre.trim().length() < 2 || nombre.trim().length() > 100 || !nombre.trim().matches(REGEX_NOMBRE)) {
            System.out.println("❌ Error: El nombre debe tener entre 2 y 100 caracteres, y solo contener letras y espacios.");
            return false;
        }
        // Límite máximo de 100 caracteres para el correo
        if (correo == null || correo.trim().length() > 100 || !correo.trim().matches(REGEX_CORREO)) {
            System.out.println("❌ Error: Estructura de correo inválida o excede el límite de 100 caracteres.");
            return false;
        }
        // La contraseña ya está limitada por su Regex de 8 a 12 caracteres
        if (password == null || !password.matches(REGEX_PASSWORD)) {
            System.out.println("❌ Error: La contraseña debe tener entre 8 y 12 caracteres, incluir una mayúscula, una minúscula y un número (sin símbolos).");
            return false;
        }
        if (idRol != 1 && idRol != 2) {
            System.out.println("❌ Error: Rol inválido (1=Sistema, 2=Escuela).");
            return false;
        }
        return true;
    }

    public boolean registrarNuevoUsuario(String nombre, String correo, String password, int idRol) {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }
        if (!validarCampos(nombre, correo, password, idRol)) return false;

        Usuario nuevo = new Usuario();
        nuevo.setNombre(nombre.trim());
        nuevo.setCorreo(correo.trim());
        nuevo.setPassword(password);
        nuevo.setIdPlantel(1); 
        nuevo.setIdRol(idRol);

        String resultado = usuarioRepo.insertar(nuevo);
        if (resultado.equals("SUCCESS")) {
            System.out.println("✅ Usuario creado exitosamente.");
            return true;
        } else if (resultado.equals("ERROR_EMAIL_DUPLICADO")) {
            System.out.println("❌ ERROR: El correo '" + correo.trim() + "' ya está registrado.");
        } else {
            System.out.println("❌ ERROR: Problema de conexión con la base de datos.");
        }
        return false;
    }

    public List<Usuario> listarUsuarios(int opcionOrden) {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return null;
        }
        String criterio = "nombre ASC"; // Por defecto
        if (opcionOrden == 2) criterio = "nombre DESC";
        if (opcionOrden == 3) criterio = "idRol ASC, nombre ASC";

        return usuarioRepo.obtenerTodos(criterio);
    }

    public boolean modificarUsuario(int id, String nombre, String correo, String password, int idRol) {
        if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
            System.out.println("⛔ ACCESO DENEGADO.");
            return false;
        }
        // ESCUDO 1: Proteger al Administrador Maestro de cambios de rol críticos
        if (id == 1 && idRol != 1) {
            System.out.println("❌ ERROR: No puedes degradar el rol del Administrador Maestro.");
            return false;
        }
        // ESCUDO 2: Evitar que un usuario modifique su propia cuenta mientras está en sesión
        if (Sesion.estaLogueado() && id == Sesion.getUsuario().getIdUsuario()) {
            System.out.println("⛔ ERROR: No puedes modificar tu propia cuenta mientras estás conectado como ese usuario.");
            return false;
        }
        // ESCUDO 3: Verificar existencia
        Usuario existente = usuarioRepo.obtenerPorId(id);
        if (existente == null) {
            System.out.println("❌ ERROR: No se encontró ningún usuario con el ID: " + id);
            return false;
        }
        // Validar formatos Regex
        if (!validarCampos(nombre, correo, password, idRol)) return false;

        Usuario actualizado = new Usuario();
        actualizado.setIdUsuario(id);
        actualizado.setNombre(nombre.trim());
        actualizado.setCorreo(correo.trim());
        actualizado.setPassword(password);
        actualizado.setIdRol(idRol);

        String resultado = usuarioRepo.actualizar(actualizado);
        if (resultado.equals("SUCCESS")) {
            System.out.println("✅ Usuario actualizado correctamente.");
            return true;
        } else if (resultado.equals("ERROR_EMAIL_DUPLICADO")) {
            System.out.println("❌ ERROR: El correo '" + correo.trim() + "' ya pertenece a otro usuario.");
        } else {
            System.out.println("❌ ERROR: No se pudieron guardar los cambios en la base de datos.");
        }
        return false;
    }

    public String eliminarUsuario(int id) {
        if (!Sesion.estaLogueado()) return "ERROR_SESION";
        
        // ESCUDO 1: Prevenimos que el usuario se borre a sí mismo
        if (id == Sesion.getUsuario().getIdUsuario()) {
            return "ERROR_MISMO_USUARIO";
        }
        
        // ESCUDO 2: Proteger al Admin Maestro (ID 1)
        if (id == 1) {
            return "ERROR_ADMIN_MAESTRO";
        }

        String res = usuarioRepo.eliminar(id); 
        if (res.equals("SUCCESS")) {
            bitacoraService.registrarMovimiento("Baja definitiva de cuenta de Usuario (ID: " + id + ")", null, null);
            return "SUCCESS";
        } 
        
        // Retornamos "ERROR_FK_USO", "ERROR_NOT_FOUND" o "ERROR_DB" directo a la interfaz
        return res; 
    }
/**
     * Genera un archivo PDF con las credenciales de acceso de un usuario.
     */
    public void exportarCredencialesPdf(int idUsuario) {
        if (!Sesion.estaLogueado()) return;

        // Buscamos al usuario en la Base de Datos
        Usuario u = usuarioRepo.obtenerPorIdConRol(idUsuario);
        
        if (u == null) {
            System.out.println("❌ ERROR: El ID de usuario especificado no existe.");
            return;
        }

        // Definimos el nombre del archivo PDF resultante
        String nombreArchivo = "Credenciales_" + u.getCorreo().replace("@", "_at_") + ".pdf";
        Document documento = new Document();

        try {
            // Inicializamos el escritor de iText vinculándolo a un archivo físico
            PdfWriter.getInstance(documento, new FileOutputStream(nombreArchivo));
            
            documento.open(); // Abrimos el documento para edición

            // --- DISEÑO Y CONTENIDO DEL PDF ---
            
            // Fuentes tipográficas para el documento
            Font fuenteTitulo = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.DARK_GRAY);
            Font fuenteSubtitulo = new Font(Font.FontFamily.HELVETICA, 12, Font.ITALIC, BaseColor.GRAY);
            Font fuenteNegrita = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.BLACK);
            Font fuenteNormal = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, BaseColor.BLACK);

            // Encabezado
            Paragraph titulo = new Paragraph("STOCK-E : GESTIÓN DE INVENTARIOS", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);

            Paragraph subtitulo = new Paragraph("Comprobante Oficial de Credenciales de Acceso", fuenteSubtitulo);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(25); // Espacio en blanco abajo del subtítulo
            documento.add(subtitulo);

            // Cuerpo del documento
            documento.add(new Paragraph("Estimado(a) " + u.getNombre() + ",", fuenteNormal));
            documento.add(Chunk.NEWLINE); // Salto de línea
            documento.add(new Paragraph("Se ha generado con éxito tu cuenta dentro de la plataforma Stock-E. "
                    + "A continuación, se detallan tus credenciales confidenciales de acceso. Por favor, "
                    + "guarda este documento en un lugar seguro.", fuenteNormal));
            documento.add(Chunk.NEWLINE);

            // Bloque de datos técnicos
            documento.add(new Paragraph("-------------------------------------------------------------------------------------------------------", fuenteSubtitulo));
            
            // Añadiendo los campos solicitados de forma limpia
            Paragraph pId = new Paragraph();
            pId.add(new Chunk("ID de Usuario: ", fuenteNegrita));
            pId.add(new Chunk(String.valueOf(u.getIdUsuario()), fuenteNormal));
            documento.add(pId);

            Paragraph pRol = new Paragraph();
            pRol.add(new Chunk("Rol Asignado: ", fuenteNegrita));
            pRol.add(new Chunk(u.getNombreRol(), fuenteNormal));
            documento.add(pRol);

            Paragraph pCorreo = new Paragraph();
            pCorreo.add(new Chunk("Correo Electrónico (Usuario): ", fuenteNegrita));
            pCorreo.add(new Chunk(u.getCorreo(), fuenteNormal));
            documento.add(pCorreo);

            Paragraph pPass = new Paragraph();
            pPass.add(new Chunk("Contraseña Temporal: ", fuenteNegrita));
            pPass.add(new Chunk(u.getPassword(), fuenteNormal)); // iText escribirá el texto plano
            documento.add(pPass);

            documento.add(new Paragraph("-------------------------------------------------------------------------------------------------------", fuenteSubtitulo));
            documento.add(Chunk.NEWLINE);

            // Pie de página de advertencia operativa
            Font fuenteAlerta = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.RED);
            Paragraph alerta = new Paragraph("AVISO DE SEGURIDAD: Esta contraseña es de uso personal e intransferible. "
                    + "Cualquier movimiento crítico realizado bajo estas credenciales quedará registrado permanentemente "
                    + "en la bitácora de auditoría del sistema.", fuenteAlerta);
            documento.add(alerta);

            // Cierre definitivo del flujo del archivo
            documento.close();
            
            System.out.println("✅ PDF generado con éxito: \"" + nombreArchivo + "\"");
            System.out.println("ℹ️ Ya puedes enviar este archivo al usuario por medios externos.");

        } catch (Exception e) {
            System.err.println("❌ Error crítico al compilar el PDF: " + e.getMessage());
        }
    }

    // Cambiamos el void por int, para que devuelva el número
public int obtenerTotalUsuarios() {
    return usuarioRepo.contarUsuariosActivos(); // Llama al método que creamos en el Repository
}
}