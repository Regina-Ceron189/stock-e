// Comentario de archivo: Punto de entrada de la aplicacion de escritorio Swing y Servidor API Web.
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.List; // <-- Faltaba importar List para que funcione el Contexto 3

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.stocke.model.Usuario;
import com.stocke.service.UsuarioService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import view.screens.MainFrame;

public class AppLauncher {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // FORZADO GLOBAL DE CONTRASTE: Obliga a todos los ComboBox a usar texto negro sobre fondo blanco
            UIManager.put("ComboBox.foreground", java.awt.Color.BLACK);
            UIManager.put("ComboBox.background", java.awt.Color.WHITE);
            UIManager.put("ComboBox.selectionForeground", java.awt.Color.WHITE);
            UIManager.put("ComboBox.selectionBackground", new java.awt.Color(41, 128, 185)); // Azul estilo Stock-E
            
        } catch (Exception e) {
            System.out.println("No se pudo cargar el estilo del sistema.");
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame ventana = new MainFrame();
            ventana.setVisible(true);
        });

        arrancarServidorWeb();
    }

    private static void arrancarServidorWeb() {
        try {
            // 1. Inicializamos el servidor en el puerto 8080
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            
            // =========================================================================
            // CONTEXTO 1: Status 
            // =========================================================================
            server.createContext("/api/status", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

                    if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(204, -1);
                        return;
                    }

                    String jsonResponse = "{\"status\":\"SUCCESS\", \"mensaje\":\"El backend de Stock-E esta respondiendo correctamente\"}";
                    byte[] bytes = jsonResponse.getBytes("UTF-8");
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                }
            });

            // =========================================================================
            // CONTEXTO 2: Login (Conexión Real a Base de Datos)
            // =========================================================================
            server.createContext("/api/login", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

                    if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(204, -1);
                        return;
                    }

                    if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                        try {
                            java.io.InputStream is = exchange.getRequestBody();
                            byte[] bodyBytes = is.readAllBytes();
                            String jsonBody = new String(bodyBytes, "UTF-8");

                            String correo = jsonBody.split("\"correo\":\"")[1].split("\"")[0];
                            String password = jsonBody.split("\"password\":\"")[1].split("\"")[0];

                            String jsonResponse;

                            try {
                                UsuarioService usuarioService = new UsuarioService(); 
                                Usuario usuarioLogueado = usuarioService.obtenerUsuarioParaWeb(correo, password);

                                if (usuarioLogueado != null) {
                                    jsonResponse = "{"
                                            + "\"status\":\"SUCCESS\","
                                            + "\"mensaje\":\"Autenticación exitosa\","
                                            + "\"usuario\": {"
                                            + "    \"nombre\":\"" + usuarioLogueado.getNombre() + "\","
                                            + "    \"correo\":\"" + usuarioLogueado.getCorreo() + "\","
                                            + "    \"idRol\":" + usuarioLogueado.getIdRol()
                                            + "}"
                                            + "}";
                                } else {
                                    jsonResponse = "{\"status\":\"ERROR\", \"mensaje\":\"Correo o contraseña incorrectos.\"}";
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                jsonResponse = "{\"status\":\"ERROR\", \"mensaje\":\"Error de conexión con la base de datos.\"}";
                            }

                            byte[] responseBytes = jsonResponse.getBytes("UTF-8");
                            exchange.sendResponseHeaders(200, responseBytes.length);
                            try (OutputStream os = exchange.getResponseBody()) {
                                os.write(responseBytes);
                            }

                        } catch (Exception e) {
                            String jsonResponse = "{\"status\":\"ERROR\", \"mensaje\":\"Error interno al procesar la solicitud.\"}";
                            byte[] responseBytes = jsonResponse.getBytes("UTF-8");
                            exchange.sendResponseHeaders(500, responseBytes.length);
                            try (OutputStream os = exchange.getResponseBody()) {
                                os.write(responseBytes);
                            }
                        }
                    } else {
                        exchange.sendResponseHeaders(405, -1); 
                    }
                }
            });

            // =========================================================================
            // CONTEXTO 3: Telemetría (Datos Reales para el Dashboard Web)
            // =========================================================================
            server.createContext("/api/telemetria", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

                    if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(204, -1);
                        return;
                    }

                    if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                        try {
                            com.stocke.service.EspacioService espacioService = new com.stocke.service.EspacioService();
                            List<com.stocke.model.EspacioWebDTO> datos = espacioService.obtenerDatosTelemetriaWeb();

                            StringBuilder jsonBuilder = new StringBuilder();
                            jsonBuilder.append("[");
                            for (int i = 0; i < datos.size(); i++) {
                                com.stocke.model.EspacioWebDTO e = datos.get(i);
                                jsonBuilder.append("{")
                                    .append("\"id\":").append(e.id).append(",")
                                    .append("\"nombre\":\"").append(e.nombre).append("\",")
                                    .append("\"tipo\":\"").append(e.tipo).append("\",")
                                    .append("\"cupo\":").append(e.cupo).append(",")
                                    .append("\"lotes\":[");
                                
                                for (int j = 0; j < e.lotes.size(); j++) {
                                    com.stocke.model.LoteWebDTO l = e.lotes.get(j);
                                    jsonBuilder.append("{")
                                        .append("\"categoria\":\"").append(l.categoria).append("\",")
                                        .append("\"funcionales\":").append(l.funcionales).append(",")
                                        .append("\"danados\":").append(l.danados)
                                        .append("}");
                                    if (j < e.lotes.size() - 1) jsonBuilder.append(",");
                                }
                                jsonBuilder.append("]}");
                                if (i < datos.size() - 1) jsonBuilder.append(",");
                            }
                            jsonBuilder.append("]");

                            byte[] responseBytes = jsonBuilder.toString().getBytes("UTF-8");
                            exchange.sendResponseHeaders(200, responseBytes.length);
                            try (OutputStream os = exchange.getResponseBody()) {
                                os.write(responseBytes);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            String errorJson = "{\"status\":\"ERROR\", \"mensaje\":\"Fallo en el servidor al obtener telemetría.\"}";
                            byte[] responseBytes = errorJson.getBytes("UTF-8");
                            exchange.sendResponseHeaders(500, responseBytes.length);
                            try (OutputStream os = exchange.getResponseBody()) {
                                os.write(responseBytes);
                            }
                        }
                    } else {
                        exchange.sendResponseHeaders(405, -1); 
                    }
                }
            });

            // 2. Encendemos el servidor
            server.setExecutor(null); 
            server.start();
            System.out.println("🚀 [Stock-E Web API] corriendo exitosamente en http://localhost:8080");

        } catch (IOException e) {
            System.err.println("❌ Error crítico al arrancar el servidor de la API: " + e.getMessage());
        }
    }
}