// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.Espacio;

public class EspacioRepository {

    // Retorna el ID del espacio creado, o -1 si falla
    public int insertarYObtenerId(Espacio e) {
        String sql = "INSERT INTO espacio (nombre, cupoAlumnos, idTipoEspacio, idPlantel) VALUES (?, ?, ?, ?)";
        // Indicamos que queremos recuperar las llaves generadas
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, e.getNombre());
            ps.setInt(2, e.getCupoAlumnos());
            ps.setInt(3, e.getIdTipoEspacio());
            ps.setInt(4, e.getIdPlantel());
            
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1); // Devolvemos el nuevo ID
                }
            }
        } catch (SQLException ex) {
            System.err.println("❌ Error BD (Espacio): " + ex.getMessage());
        }
        return -1;
    }

    public List<Espacio> obtenerPorPlantel(int idPlantel) {
        List<Espacio> lista = new ArrayList<>();
        String sql = "SELECT e.*, t.nombre AS nombreTipo FROM espacio e " +
                     "INNER JOIN tipoespacio t ON e.idTipoEspacio = t.idTipoEspacio " +
                     "WHERE e.idPlantel = ? ORDER BY e.nombre ASC";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPlantel);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Espacio e = new Espacio();
                    e.setIdEspacio(rs.getInt("idEspacio"));
                    e.setNombre(rs.getString("nombre"));
                    e.setCupoAlumnos(rs.getInt("cupoAlumnos"));
                    e.setIdTipoEspacio(rs.getInt("idTipoEspacio"));
                    e.setIdPlantel(rs.getInt("idPlantel"));
                    e.setNombreTipo(rs.getString("nombreTipo"));
                    lista.add(e);
                }
            }
        } catch (SQLException ex) { System.err.println("❌ Error BD: " + ex.getMessage()); }
        return lista;
    }

    public String eliminar(int idEspacio) {
        String sql = "DELETE FROM espacio WHERE idEspacio = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEspacio);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) return "ERROR_FK_USO"; // Tiene recursos adentro
            return "ERROR_DB";
        }
    }

    public boolean autorizarRecursoEnEspacio(int idEspacio, int idRecursoMaestro) {
        String sql = "INSERT IGNORE INTO espacio_recurso_permitido (idEspacio, idRecursoMaestro) VALUES (?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEspacio);
            ps.setInt(2, idRecursoMaestro);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("❌ ERROR BD (Permisos de Espacio): " + e.getMessage());
            return false;
        }
    }

    // 1. Método para obtener los recursos maestros autorizados en un espacio
    public List<com.stocke.model.RecursoMaestro> obtenerRecursosPermitidos(int idEspacio) {
        List<com.stocke.model.RecursoMaestro> lista = new ArrayList<>();
        // Hacemos un JOIN para cruzar los IDs permitidos con los nombres reales de los recursos
        String sql = "SELECT rm.idRecursoMaestro, rm.nombre, rm.descripcion, rm.esIndividual " +
                     "FROM espacio_recurso_permitido erp " +
                     "INNER JOIN recursomaestro rm ON erp.idRecursoMaestro = rm.idRecursoMaestro " +
                     "WHERE erp.idEspacio = ?";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setInt(1, idEspacio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.stocke.model.RecursoMaestro rm = new com.stocke.model.RecursoMaestro();
                    rm.setIdRecursoMaestro(rs.getInt("idRecursoMaestro"));
                    rm.setNombre(rs.getString("nombre"));
                    rm.setDescripcion(rs.getString("descripcion"));
                    rm.setEsIndividual(rs.getBoolean("esIndividual"));
                    lista.add(rm);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR BD al consultar permisos: " + e.getMessage());
        }
        return lista;
    }

    // 2. Método para revocar/eliminar un permiso
    public boolean revocarRecurso(int idEspacio, int idRecursoMaestro) {
        String sql = "DELETE FROM espacio_recurso_permitido WHERE idEspacio = ? AND idRecursoMaestro = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setInt(1, idEspacio);
            ps.setInt(2, idRecursoMaestro);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ ERROR BD al revocar permiso: " + e.getMessage());
            return false;
        }
    }

    // Consulta cruzada: Filtra recursos que estén permitidos en el espacio Y pertenezcan a la categoría seleccionada
    public List<com.stocke.model.RecursoMaestro> obtenerRecursosPermitidosPorTipo(int idEspacio, int idTipoRecurso) {
        List<com.stocke.model.RecursoMaestro> lista = new ArrayList<>();
        
        String sql = "SELECT rm.idRecursoMaestro, rm.nombre, rm.descripcion, rm.esIndividual " +
                     "FROM espacio_recurso_permitido erp " +
                     "INNER JOIN recursomaestro rm ON erp.idRecursoMaestro = rm.idRecursoMaestro " +
                     "WHERE erp.idEspacio = ? AND rm.idTipoRecurso = ?";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setInt(1, idEspacio);
            ps.setInt(2, idTipoRecurso);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.stocke.model.RecursoMaestro rm = new com.stocke.model.RecursoMaestro();
                    rm.setIdRecursoMaestro(rs.getInt("idRecursoMaestro"));
                    rm.setNombre(rs.getString("nombre"));
                    rm.setDescripcion(rs.getString("descripcion"));
                    rm.setEsIndividual(rs.getBoolean("esIndividual"));
                    lista.add(rm);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ ERROR BD al filtrar permisos cruzados: " + e.getMessage());
        }
        return lista;
    }
}