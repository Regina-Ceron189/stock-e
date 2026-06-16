// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.Bitacora;

public class BitacoraRepository {

    // Método genérico para guardar CUALQUIER movimiento crítico
    public void registrar(Bitacora b) {
        String sql = "INSERT INTO bitacora (descripcionAccion, fechaHora, idUsuario, idEspacio, idInstancia) VALUES (?, NOW(), ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, b.getDescripcionAccion());
            
            // idUsuario es obligatorio (alguien tuvo que hacer la acción)
            ps.setInt(2, b.getIdUsuario()); 
            
            // Manejo de nulos para Espacio
            if (b.getIdEspacio() != null) ps.setInt(3, b.getIdEspacio());
            else ps.setNull(3, Types.INTEGER);

            // Manejo de nulos para Instancia
            if (b.getIdInstancia() != null) ps.setInt(4, b.getIdInstancia());
            else ps.setNull(4, Types.INTEGER);

            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error interno al registrar bitácora: " + e.getMessage());
        }
    }

    // Obtenemos el historial, limitando a los últimos 100 para eficiencia
    public List<Bitacora> obtenerHistorialReciente() {
        List<Bitacora> lista = new ArrayList<>();
        String sql = "SELECT * FROM bitacora ORDER BY fechaHora DESC LIMIT 100";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Bitacora b = new Bitacora();
                b.setIdMovimiento(rs.getInt("idMovimiento"));
                b.setDescripcionAccion(rs.getString("descripcionAccion"));
                b.setFechaHora(rs.getTimestamp("fechaHora"));
                
                b.setIdUsuario(rs.getInt("idUsuario"));
                
                int idEspacio = rs.getInt("idEspacio");
                b.setIdEspacio(rs.wasNull() ? null : idEspacio);
                
                int idInstancia = rs.getInt("idInstancia");
                b.setIdInstancia(rs.wasNull() ? null : idInstancia);
                
                lista.add(b);
            }
        } catch (SQLException e) { 
            System.err.println("❌ Error al consultar bitácora: " + e.getMessage()); 
        }
        return lista;
    }
    // Nuevo método para filtrar eficientemente desde el motor SQL
    public List<Bitacora> obtenerHistorialPorRol(int idRol) {
        List<Bitacora> lista = new ArrayList<>();
        // El INNER JOIN nos permite filtrar por rol sin necesidad de traer datos del usuario que no usaremos
        String sql = "SELECT b.* FROM bitacora b " +
                     "INNER JOIN usuario u ON b.idUsuario = u.idUsuario " +
                     "WHERE u.idRol = ? " +
                     "ORDER BY b.fechaHora DESC LIMIT 100";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setInt(1, idRol);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bitacora b = new Bitacora();
                    b.setIdMovimiento(rs.getInt("idMovimiento"));
                    b.setDescripcionAccion(rs.getString("descripcionAccion"));
                    b.setFechaHora(rs.getTimestamp("fechaHora"));
                    
                    b.setIdUsuario(rs.getInt("idUsuario"));
                    
                    int idEspacio = rs.getInt("idEspacio");
                    b.setIdEspacio(rs.wasNull() ? null : idEspacio);
                    
                    int idInstancia = rs.getInt("idInstancia");
                    b.setIdInstancia(rs.wasNull() ? null : idInstancia);
                    
                    lista.add(b);
                }
            }
        } catch (SQLException e) { 
            System.err.println("❌ Error al consultar bitácora por rol: " + e.getMessage()); 
        }
        return lista;
    }
    
public String obtenerUltimoMovimiento() {
    String sql = "SELECT descripcionAccion FROM bitacora ORDER BY fechaHora DESC LIMIT 1";
    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getString(1);
    } catch (SQLException e) { e.printStackTrace(); }
    return "Sin registros";
}
}