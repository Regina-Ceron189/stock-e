// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.Usuario;

public class UsuarioRepository {

    public String insertar(Usuario u) {
    String sql = "INSERT INTO usuario (nombre, correo, password, idPlantel, idRol) VALUES (?, ?, ?, ?, ?)";
    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
         
        ps.setString(1, u.getNombre());
        ps.setString(2, u.getCorreo());
        ps.setString(3, u.getPassword());
        ps.setInt(4, u.getIdPlantel());
        ps.setInt(5, u.getIdRol());
        ps.executeUpdate();
        return "SUCCESS";

    } catch (SQLException e) {
        // AÑADE ESTO PARA VER EL ERROR REAL
        System.err.println("--- ERROR SQL DETALLADO ---");
        System.err.println("Código de error: " + e.getErrorCode());
        System.err.println("Mensaje: " + e.getMessage());
        
        if (e.getErrorCode() == 1062) return "ERROR_EMAIL_DUPLICADO";
        return "ERROR_DB";
    }
}

    public Usuario autenticar(String correo, String password) {
        String sql = "SELECT * FROM usuario WHERE correo = ? AND password = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("idUsuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setCorreo(rs.getString("correo"));
                    u.setIdPlantel(rs.getInt("idPlantel"));
                    u.setIdRol(rs.getInt("idRol"));
                    return u;
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return null;
    }

    // BUSCAR UN USUARIO POR ID (Para validaciones previas)
    public Usuario obtenerPorId(int idUsuario) {
        String sql = "SELECT * FROM usuario WHERE idUsuario = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("idUsuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setCorreo(rs.getString("correo"));
                    u.setIdPlantel(rs.getInt("idPlantel"));
                    u.setIdRol(rs.getInt("idRol"));
                    return u;
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD al buscar ID: " + e.getMessage()); }
        return null;
    }

    // LISTAR CON ORDEN DINÁMICO
    public List<Usuario> obtenerTodos(String orderCriteria) {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, nombre, correo, idPlantel, idRol FROM usuario ORDER BY " + orderCriteria;
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setIdPlantel(rs.getInt("idPlantel"));
                u.setIdRol(rs.getInt("idRol"));
                lista.add(u);
            }
        } catch (SQLException e) { System.err.println("❌ Error BD al listar: " + e.getMessage()); }
        return lista;
    }

    // ACTUALIZAR USUARIO
    public String actualizar(Usuario u) {
        String sql = "UPDATE usuario SET nombre = ?, correo = ?, password = ?, idRol = ? WHERE idUsuario = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            ps.setString(3, u.getPassword());
            ps.setInt(4, u.getIdRol());
            ps.setInt(5, u.getIdUsuario());
            
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "ERROR_EMAIL_DUPLICADO";
            return "ERROR_DB";
        }
    }

   // ELIMINAR USUARIO
    public String eliminar(int idUsuario) {
        String sql = "DELETE FROM usuario WHERE idUsuario = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            // Capturamos el error 1451: Integridad Referencial (Tiene historial en bitácora)
            if (e.getErrorCode() == 1451) return "ERROR_FK_USO"; 
            return "ERROR_DB";
        }
    }
    public Usuario obtenerPorIdConRol(int idUsuario) {
        // Seleccionamos los datos del usuario y el nombre del rol usando un JOIN
        String sql = "SELECT u.*, r.nombre AS nombreRol FROM usuario u " +
                     "INNER JOIN rol r ON u.idRol = r.idRol " +
                     "WHERE u.idUsuario = ?";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, idUsuario);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("idUsuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setCorreo(rs.getString("correo"));
                    u.setPassword(rs.getString("password"));
                    u.setIdRol(rs.getInt("idRol"));
                    
                    // Usaremos un truco: podemos guardar temporalmente el nombre del rol 
                    // en un atributo o pasarlo directamente. Si tu modelo Usuario no tiene 
                    // el campo 'nombreRol', puedes agregárselo como propiedad efímera.
                    u.setNombreRol(rs.getString("nombreRol")); 
                    
                    return u;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al consultar usuario para PDF: " + e.getMessage());
        }
        return null;
    }

    public int contarUsuariosActivos() {
    String sql = "SELECT COUNT(*) FROM usuario"; // Ajusta tu condición de activo
    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getInt(1);
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}
}