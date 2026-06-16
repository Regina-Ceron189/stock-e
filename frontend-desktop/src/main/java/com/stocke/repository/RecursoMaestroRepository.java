// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.RecursoMaestro;

public class RecursoMaestroRepository {

    public String insertar(RecursoMaestro r) {
        // CAMBIO: Añadido esIndividual al INSERT
        String sql = "INSERT INTO recursomaestro (nombre, descripcion, idTipoRecurso, esIndividual) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getNombre());
            ps.setString(2, r.getDescripcion());
            ps.setInt(3, r.getIdTipoRecurso());
            ps.setBoolean(4, r.isEsIndividual()); // Nuevo parámetro
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "ERROR_DUPLICADO";
            return "ERROR_DB";
        }
    }

    public List<RecursoMaestro> obtenerPorTipo(int idTipoRecurso) {
        List<RecursoMaestro> lista = new ArrayList<>();
        // CAMBIO: Añadido esIndividual al SELECT
        String sql = "SELECT idRecursoMaestro, nombre, descripcion, idTipoRecurso, esIndividual FROM recursomaestro WHERE idTipoRecurso = ? ORDER BY nombre ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTipoRecurso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RecursoMaestro r = new RecursoMaestro();
                    r.setIdRecursoMaestro(rs.getInt("idRecursoMaestro"));
                    r.setNombre(rs.getString("nombre"));
                    r.setDescripcion(rs.getString("descripcion"));
                    r.setIdTipoRecurso(rs.getInt("idTipoRecurso"));
                    r.setEsIndividual(rs.getBoolean("esIndividual")); // Mapeo del nuevo campo
                    lista.add(r);
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return lista;
    }

    // ==========================================
    // NUEVO MÉTODO PARA LLENAR LA TABLA GENERAL
    // ==========================================
    public List<RecursoMaestro> obtenerTodos() {
        List<RecursoMaestro> lista = new ArrayList<>();
        String sql = "SELECT idRecursoMaestro, nombre, descripcion, idTipoRecurso, esIndividual FROM recursomaestro ORDER BY nombre ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                RecursoMaestro r = new RecursoMaestro();
                r.setIdRecursoMaestro(rs.getInt("idRecursoMaestro"));
                r.setNombre(rs.getString("nombre"));
                r.setDescripcion(rs.getString("descripcion"));
                r.setIdTipoRecurso(rs.getInt("idTipoRecurso"));
                r.setEsIndividual(rs.getBoolean("esIndividual"));
                lista.add(r);
            }
        } catch (SQLException e) { 
            System.err.println("❌ Error BD: " + e.getMessage()); 
        }
        return lista;
    }

    public RecursoMaestro obtenerPorId(int id) {
        String sql = "SELECT * FROM recursomaestro WHERE idRecursoMaestro = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RecursoMaestro r = new RecursoMaestro();
                    r.setIdRecursoMaestro(rs.getInt("idRecursoMaestro"));
                    r.setNombre(rs.getString("nombre"));
                    r.setDescripcion(rs.getString("descripcion"));
                    r.setIdTipoRecurso(rs.getInt("idTipoRecurso"));
                    r.setEsIndividual(rs.getBoolean("esIndividual")); // Mapeo del nuevo campo
                    return r;
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return null;
    }

    public String actualizar(RecursoMaestro r) {
        // CAMBIO: Añadido esIndividual al UPDATE
        String sql = "UPDATE recursomaestro SET nombre = ?, descripcion = ?, idTipoRecurso = ?, esIndividual = ? WHERE idRecursoMaestro = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getNombre());
            ps.setString(2, r.getDescripcion());
            ps.setInt(3, r.getIdTipoRecurso());
            ps.setBoolean(4, r.isEsIndividual()); // Nuevo parámetro
            ps.setInt(5, r.getIdRecursoMaestro()); // El ID pasa a ser la posición 5
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "ERROR_DUPLICADO";
            return "ERROR_DB";
        }
    }

    public String eliminar(int id) {
        String sql = "DELETE FROM recursomaestro WHERE idRecursoMaestro = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) return "ERROR_FK_USO"; 
            return "ERROR_DB";
        }
    }

    public int contarTotalRecursos() {
    String sql = "SELECT COUNT(*) FROM recursomaestro";
    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getInt(1);
    } catch (SQLException e) { e.printStackTrace(); }
    return 0;
}
}