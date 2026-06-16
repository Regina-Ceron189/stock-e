// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.TipoEspacio;

public class TipoEspacioRepository {

    public String insertar(TipoEspacio te) {
        String sql = "INSERT INTO tipoEspacio (nombre) VALUES (?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setString(1, te.getNombre());
            ps.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) { 
            if (e.getErrorCode() == 1062) return "ERROR_DUPLICADO";
            return "ERROR_DB";
        }
    }

    public List<TipoEspacio> obtenerTodos() {
        List<TipoEspacio> lista = new ArrayList<>();
        String sql = "SELECT idTipoEspacio, nombre FROM tipoEspacio ORDER BY nombre ASC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                TipoEspacio te = new TipoEspacio();
                te.setIdTipoEspacio(rs.getInt("idTipoEspacio"));
                te.setNombre(rs.getString("nombre"));
                lista.add(te);
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return lista;
    }

    public TipoEspacio obtenerPorId(int idTipoEspacio) {
        String sql = "SELECT * FROM tipoEspacio WHERE idTipoEspacio = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTipoEspacio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoEspacio te = new TipoEspacio();
                    te.setIdTipoEspacio(rs.getInt("idTipoEspacio"));
                    te.setNombre(rs.getString("nombre"));
                    return te;
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return null;
    }

    public String actualizar(TipoEspacio te) {
        String sql = "UPDATE tipoEspacio SET nombre = ? WHERE idTipoEspacio = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, te.getNombre());
            ps.setInt(2, te.getIdTipoEspacio());
            
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "ERROR_DUPLICADO";
            return "ERROR_DB";
        }
    }

    public String eliminar(int idTipoEspacio) {
        String sql = "DELETE FROM tipoEspacio WHERE idTipoEspacio = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTipoEspacio);
            return ps.executeUpdate() > 0 ? "SUCCESS" : "ERROR_NOT_FOUND";
        } catch (SQLException e) {
            // El código 1451 significa que hay espacios usando este tipo. Es un error crítico de Foreign Key.
            if (e.getErrorCode() == 1451) return "ERROR_FK_USO";
            return "ERROR_DB";
        }
    }
}