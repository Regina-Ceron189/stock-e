// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.TipoRecurso;

public class TipoRecursoRepository {

    public String insertar(TipoRecurso tr) {
        String sql = "INSERT INTO tiporecurso (nombre) VALUES (?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tr.getNombre());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "ERROR_DUPLICADO";
            return "ERROR_DB";
        }
    }

    public List<TipoRecurso> obtenerTodos() {
        List<TipoRecurso> lista = new ArrayList<>();
        String sql = "SELECT idTipoRecurso, nombre FROM tiporecurso ORDER BY nombre ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoRecurso tr = new TipoRecurso();
                tr.setIdTipoRecurso(rs.getInt("idTipoRecurso"));
                tr.setNombre(rs.getString("nombre"));
                lista.add(tr);
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return lista;
    }

    public TipoRecurso obtenerPorId(int id) {
        String sql = "SELECT * FROM tiporecurso WHERE idTipoRecurso = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoRecurso tr = new TipoRecurso();
                    tr.setIdTipoRecurso(rs.getInt("idTipoRecurso"));
                    tr.setNombre(rs.getString("nombre"));
                    return tr;
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return null;
    }

    public String actualizar(TipoRecurso tr) {
        String sql = "UPDATE tiporecurso SET nombre = ? WHERE idTipoRecurso = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tr.getNombre());
            ps.setInt(2, tr.getIdTipoRecurso());
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "ERROR_DUPLICADO";
            return "ERROR_DB";
        }
    }

    public String eliminar(int id) {
        String sql = "DELETE FROM tiporecurso WHERE idTipoRecurso = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) return "ERROR_FK_USO"; 
            return "ERROR_DB";
        }
    }
}