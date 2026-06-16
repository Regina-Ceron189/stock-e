// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import com.stocke.model.Sesion;

public class MainFrame extends JFrame {
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Declaramos las pantallas como objetos
    private PantallaLogin pantallaLogin;
    private PantallaDashboard pantallaDashboard;

    public MainFrame() {
        setTitle("Stock-E - Sistema de Gestión");
        setSize(1280, 720);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        pantallaLogin = new PantallaLogin(this);
        mainPanel.add(pantallaLogin, "LOGIN");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    public void mostrarDashboard(String rolUsuario) {
        // Creamos el dashboard solo cuando el login es exitoso
        pantallaDashboard = new PantallaDashboard(this, rolUsuario);
        mainPanel.add(pantallaDashboard, "DASHBOARD");
        cardLayout.show(mainPanel, "DASHBOARD");
    }

    public void ejecutarCerrarSesion() {
        // 1. Matamos la memoria (Ya lo tienes bien)
        Sesion.cerrar(); 

        // 2. Destruimos la pantalla vieja
        if (pantallaDashboard != null) {
            mainPanel.remove(pantallaDashboard);
            pantallaDashboard = null; 
        }

        // 3. ✨ MANDAMOS LA ORDEN DE LIMPIAR LAS CAJAS DE TEXTO ✨
        if (pantallaLogin != null) {
            pantallaLogin.limpiarCampos();
        }

        // 4. Regresamos a la vista
        cardLayout.show(mainPanel, "LOGIN");
    }
}