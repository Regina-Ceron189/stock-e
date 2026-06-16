// Comentario de archivo: Configuracion compartida para abrir conexiones con la base de datos.
package com.stocke.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DatabaseConnection {
    public static Connection getConnection() {
        Properties prop = new Properties();
        try {
            // Busca el archivo de configuracion desde la raiz o desde el modulo actual.
            Path configPath = encontrarConfigProperties();
            try (InputStream input = Files.newInputStream(configPath)) {
                prop.load(input);
            }
            
            return DriverManager.getConnection(
                prop.getProperty("db.url"),
                prop.getProperty("db.user"),
                prop.getProperty("db.password")
            );
        } catch (Exception e) {
            System.err.println("❌ ERROR FATAL DE CONEXIÓN:");
            // Esto imprimirá el motivo exacto del fallo (archivo no encontrado, mala contraseña, etc.)
            e.printStackTrace(); 
            return null;
        }
    }

    private static Path encontrarConfigProperties() {
        // Rutas soportadas para ejecutar desde VS Code, Maven o la carpeta del modulo.
        Path[] rutasPosibles = {
            Paths.get("config.properties"),
            Paths.get("backend", "config.properties"),
            Paths.get("frontend-desktop", "config.properties")
        };

        for (Path ruta : rutasPosibles) {
            if (Files.exists(ruta)) {
                return ruta;
            }
        }

        throw new IllegalStateException("No se encontro config.properties en las rutas esperadas.");
    }
}
