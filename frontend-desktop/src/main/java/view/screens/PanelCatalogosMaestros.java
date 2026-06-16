// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;

public class PanelCatalogosMaestros extends JPanel {
    
    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PESTANAS = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);

    public PanelCatalogosMaestros() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);

        // HACK PARA WINDOWS L&F: Forzar colores oscuros en las pestañas antes de crearlas
        UIManager.put("TabbedPane.background", COLOR_PESTANAS);
        UIManager.put("TabbedPane.foreground", COLOR_TEXTO);
        UIManager.put("TabbedPane.selected", new Color(13, 110, 253)); // Pestaña activa en azul vivo
        UIManager.put("TabbedPane.contentAreaColor", COLOR_FONDO);

        JTabbedPane panelPestanas = new JTabbedPane(JTabbedPane.TOP);
        panelPestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelPestanas.setBackground(COLOR_PESTANAS);
        panelPestanas.setForeground(COLOR_TEXTO);
        panelPestanas.setOpaque(true);

        // Inyección modular
        panelPestanas.addTab("📦 Plantillas de Recursos", new PanelRecursosMaestros());
        panelPestanas.addTab("🏷️ Categorías de Recursos", new PanelTiposRecurso());
        panelPestanas.addTab("🏫 Tipos de Espacio Físico", new PanelTiposEspacio());

        add(panelPestanas, BorderLayout.CENTER);
    }
}