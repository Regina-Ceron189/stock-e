package com.stocke.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Cambia estos datos si tu usuario o contraseña de MySQL son diferentes
    private static final String URL = "jdbc:mysql://localhost:3306/stocke_db";
    private static final String USER = "root"; 
    private static final String PASSWORD = "GA7reg@108";

    public static Connection getConnection() {
        Connection con = null;
        try {
            // 1. FORZAMOS A JAVA A CARGAR EL DRIVER DE MYSQL EN MEMORIA
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 2. INTENTAMOS LA CONEXIÓN
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            
        } catch (ClassNotFoundException e) {
            System.err.println("❌ ERROR CRÍTICO: El Driver de MySQL no está en el Classpath. Revisa tu pom.xml y VS Code.");
        } catch (SQLException e) {
            System.err.println("❌ ERROR CRÍTICO: La base de datos está apagada o las credenciales son incorrectas.");
        }
        
        return con; // Si falla, regresará null, pero no colapsará sin avisar.
    }
}