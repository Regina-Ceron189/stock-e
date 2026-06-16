// Comentario de archivo: Repositorio encargado de consultar y actualizar datos en la base de datos.
package com.stocke.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.stocke.config.DatabaseConnection;
import com.stocke.model.RecursoInstancia;

public class RecursoInstanciaRepository {

    // Inserción masiva para alta eficiencia
    public boolean insertarLote(List<RecursoInstancia> instancias) {
        if (instancias == null || instancias.isEmpty()) return true;

        String sql = "INSERT INTO recursoInstancia (numSerie, idEstado, idRecursoMaestro, idEspacio) VALUES (?, ?, ?, ?)";
        
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false); // Iniciamos transacción
            
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (RecursoInstancia r : instancias) {
                    ps.setString(1, r.getNumSerie());
                    ps.setInt(2, r.getIdEstado());
                    ps.setInt(3, r.getIdRecursoMaestro());
                    ps.setInt(4, r.getIdEspacio());
                    ps.addBatch(); // Lo añadimos al lote
                }
                ps.executeBatch(); // Ejecutamos todas de golpe
                con.commit(); // Confirmamos transacción
                return true;
            } catch (SQLException ex) {
                con.rollback(); // Si algo falla, revertimos TODO el lote
                System.err.println("❌ Error al insertar lote: " + ex.getMessage());
            }
        } catch (SQLException ex) {
            System.err.println("❌ Error de conexión: " + ex.getMessage());
        }
        return false;
    }

    // 1. Obtener todos los IDs físicos de un tipo de recurso en un espacio
    public List<Integer> obtenerIdsFisicos(int idEspacio, int idRecursoMaestro) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT idInstancia FROM recursoInstancia WHERE idEspacio = ? AND idRecursoMaestro = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEspacio);
            ps.setInt(2, idRecursoMaestro);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) ids.add(rs.getInt("idInstancia"));
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return ids;
    }

    // 2. Actualizar el estado de instancias específicas usando Lotes (Batch)
    public boolean actualizarEstadoLote(List<Integer> idsInstancias, int nuevoIdEstado) {
        if (idsInstancias.isEmpty()) return true;
        String sql = "UPDATE recursoInstancia SET idEstado = ? WHERE idInstancia = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            con.setAutoCommit(false);
            for (Integer id : idsInstancias) {
                ps.setInt(1, nuevoIdEstado);
                ps.setInt(2, id);
                ps.addBatch();
            }
            ps.executeBatch();
            con.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar estados en lote: " + e.getMessage());
            return false;
        }
    }

    public List<com.stocke.model.DetalleInventario> obtenerDetalleAgrupadoPorEspacio(int idEspacio) {
        List<com.stocke.model.DetalleInventario> lista = new ArrayList<>();
        String sql = "SELECT rm.nombre, rm.esIndividual, " +
                     "SUM(CASE WHEN ri.idEstado = 1 THEN 1 ELSE 0 END) as activos, " +
                     "SUM(CASE WHEN ri.idEstado = 2 THEN 1 ELSE 0 END) as inactivos, " +
                     "SUM(CASE WHEN ri.idEstado = 3 THEN 1 ELSE 0 END) as bajas " +
                     "FROM recursoInstancia ri " +
                     "INNER JOIN recursoMaestro rm ON ri.idRecursoMaestro = rm.idRecursoMaestro " +
                     "WHERE ri.idEspacio = ? " +
                     "GROUP BY ri.idRecursoMaestro, rm.nombre, rm.esIndividual";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEspacio);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    com.stocke.model.DetalleInventario d = new com.stocke.model.DetalleInventario();
                    d.nombreRecurso = rs.getString("nombre");
                    d.esIndividual = rs.getBoolean("esIndividual");
                    d.activos = rs.getInt("activos");
                    d.inactivos = rs.getInt("inactivos");
                    d.bajas = rs.getInt("bajas");
                    lista.add(d);
                }
            }
        } catch (SQLException e) { System.err.println("❌ Error BD: " + e.getMessage()); }
        return lista;
    }

    // Eliminar un lote específico de IDs de la base de datos
    public boolean eliminarLote(List<Integer> idsInstancias) {
        if (idsInstancias == null || idsInstancias.isEmpty()) return true;
        
        String sql = "DELETE FROM recursoInstancia WHERE idInstancia = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            con.setAutoCommit(false);
            for (Integer id : idsInstancias) {
                ps.setInt(1, id);
                ps.addBatch();
            }
            ps.executeBatch();
            con.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ ERROR al eliminar lote operativo: " + e.getMessage());
            return false;
        }
    }

    // 1. Extraer una cantidad exacta de IDs según su estado operativo
    public List<Integer> obtenerIdsFisicosPorEstado(int idEspacio, int idRecursoMaestro, int idEstado, int limite) {
        List<Integer> ids = new ArrayList<>();
        if (limite <= 0) return ids; // Optimización: no ir a la BD si piden 0
        
        String sql = "SELECT idInstancia FROM recursoInstancia WHERE idEspacio = ? AND idRecursoMaestro = ? AND idEstado = ? LIMIT ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEspacio);
            ps.setInt(2, idRecursoMaestro);
            ps.setInt(3, idEstado);
            ps.setInt(4, limite);
            
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) ids.add(rs.getInt("idInstancia"));
            }
        } catch (SQLException e) { 
            System.err.println("❌ Error BD (Extracción por Estado): " + e.getMessage()); 
        }
        return ids;
    }

    // 2. Transferencia masiva reasignando la llave foránea
    public boolean transferirLote(List<Integer> idsInstancias, int idEspacioDestino) {
        if (idsInstancias == null || idsInstancias.isEmpty()) return true;
        
        String sql = "UPDATE recursoInstancia SET idEspacio = ? WHERE idInstancia = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            con.setAutoCommit(false);
            for (Integer id : idsInstancias) {
                ps.setInt(1, idEspacioDestino);
                ps.setInt(2, id);
                ps.addBatch();
            }
            ps.executeBatch();
            con.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Error al transferir lote: " + e.getMessage());
            return false;
        }
    }

    // Obtener las cantidades agrupadas de un solo recurso en un espacio
    public com.stocke.model.DetalleInventario obtenerDetalleRecursoEnEspacio(int idEspacio, int idRecursoMaestro) {
        String sql = "SELECT rm.nombre, rm.esIndividual, " +
                     "SUM(CASE WHEN ri.idEstado = 1 THEN 1 ELSE 0 END) as activos, " +
                     "SUM(CASE WHEN ri.idEstado = 2 THEN 1 ELSE 0 END) as inactivos, " +
                     "SUM(CASE WHEN ri.idEstado = 3 THEN 1 ELSE 0 END) as bajas " +
                     "FROM recursoInstancia ri " +
                     "INNER JOIN recursomaestro rm ON ri.idRecursoMaestro = rm.idRecursoMaestro " +
                     "WHERE ri.idEspacio = ? AND ri.idRecursoMaestro = ? " +
                     "GROUP BY ri.idRecursoMaestro, rm.nombre, rm.esIndividual";
                     
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
             
            ps.setInt(1, idEspacio);
            ps.setInt(2, idRecursoMaestro);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    com.stocke.model.DetalleInventario d = new com.stocke.model.DetalleInventario();
                    d.nombreRecurso = rs.getString("nombre");
                    d.esIndividual = rs.getBoolean("esIndividual");
                    d.activos = rs.getInt("activos");
                    d.inactivos = rs.getInt("inactivos");
                    d.bajas = rs.getInt("bajas");
                    return d;
                }
            }
        } catch (SQLException e) { 
            System.err.println("❌ Error BD (Dashboard Específico): " + e.getMessage()); 
        }
        return null; // Retorna nulo si no hay recursos físicos de este tipo
    }
}