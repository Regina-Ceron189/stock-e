// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.stocke.config.DatabaseConnection;

public class ConfiguracionRepository {

    // Extrae el valor actual de la base de datos
    public double obtenerValor(String clave) {
        String sql = "SELECT valor FROM configuracion WHERE clave = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, clave);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("valor");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener configuración: " + e.getMessage());
        }
        return 0.6; // Valor por defecto seguro en caso de que la BD falle
    }

    // Actualiza el parámetro en la base de datos
    public boolean actualizarValor(String clave, double nuevoValor) {
        String sql = "UPDATE configuracion SET valor = ? WHERE clave = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setDouble(1, nuevoValor);
            ps.setString(2, clave);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar configuración: " + e.getMessage());
            return false;
        }
    }
}