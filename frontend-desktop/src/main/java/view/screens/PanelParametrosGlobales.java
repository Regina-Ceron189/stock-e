// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.stocke.model.Sesion;
import com.stocke.service.ConfiguracionService;

public class PanelParametrosGlobales extends JPanel {

    private final ConfiguracionService configuracionService = new ConfiguracionService();

    private JLabel lblIndiceActual;
    private JTextField txtNuevoIndice;
    private JButton btnGuardarConfig;

    // Colores base del panel central
    private final Color COLOR_FONDO = new Color(18, 18, 24);
    private final Color COLOR_PANEL_INTERNO = new Color(28, 28, 36);
    private final Color COLOR_TEXTO = new Color(240, 240, 245);
    private final Color COLOR_BORDE = new Color(50, 50, 65);
    
    // El azul acero vivo y claro para destacar botones y contornos interactivos
    private final Color COLOR_AZUL_ACERO_VIVO = new Color(51, 153, 255); 

    public PanelParametrosGlobales() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        add(construirFormulario(), BorderLayout.CENTER);
        configurarEventos();
        actualizarVisorIndiceUI(); // Carga el dato al abrir la pantalla
    }

    private JPanel construirFormulario() {
        JPanel panelPadre = new JPanel(new GridBagLayout());
        panelPadre.setBackground(COLOR_FONDO);

        JPanel contenedorForm = new JPanel(new GridBagLayout());
        contenedorForm.setBackground(COLOR_PANEL_INTERNO);
        
        // Aplicando el azul vivo al contorno del panel principal
        contenedorForm.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COLOR_AZUL_ACERO_VIVO, 2), 
            "⚙️ Configuración Algorítmica del Sistema", 
            0, 0, new Font("Segoe UI", Font.BOLD, 16), COLOR_AZUL_ACERO_VIVO));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblIndiceActual = new JLabel("Cargando métricas desde MySQL...");
        lblIndiceActual.setForeground(COLOR_TEXTO);
        lblIndiceActual.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JLabel lblInstruccion = new JLabel("Ingresa el nuevo Umbral Crítico de Disponibilidad (Decimal entre 0.01 y 1.00):");
        lblInstruccion.setForeground(COLOR_TEXTO);
        lblInstruccion.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtNuevoIndice = new JTextField();
        txtNuevoIndice.setBackground(COLOR_FONDO);
        txtNuevoIndice.setForeground(COLOR_TEXTO);
        txtNuevoIndice.setCaretColor(Color.WHITE);
        txtNuevoIndice.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtNuevoIndice.setPreferredSize(new Dimension(150, 35));
        // Contorno claro para el input
        txtNuevoIndice.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_AZUL_ACERO_VIVO, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        btnGuardarConfig = new JButton("Aplicar Parámetro Global") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? COLOR_AZUL_ACERO_VIVO : COLOR_BORDE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btnGuardarConfig.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGuardarConfig.setForeground(Color.WHITE);
        btnGuardarConfig.setFocusPainted(false);
        btnGuardarConfig.setContentAreaFilled(false);
        btnGuardarConfig.setBorderPainted(false);
        btnGuardarConfig.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardarConfig.setPreferredSize(new Dimension(250, 40));

        // Acomodo en el Grid
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; contenedorForm.add(lblIndiceActual, gbc);
        gbc.gridy = 1; contenedorForm.add(lblInstruccion, gbc);
        gbc.gridy = 2; contenedorForm.add(txtNuevoIndice, gbc);
        gbc.gridy = 3; gbc.insets = new Insets(30, 20, 20, 20); contenedorForm.add(btnGuardarConfig, gbc);

        panelPadre.add(contenedorForm);
        return panelPadre;
    }

    private void actualizarVisorIndiceUI() {
        new Thread(() -> {
            try {
                // Requiere que tengas el método obtenerIndiceCriticoActual() en ConfiguracionService
                double valor = configuracionService.obtenerIndiceCriticoActual();
                SwingUtilities.invokeLater(() -> {
                    lblIndiceActual.setText("Umbral Crítico Actual: " + valor + " (Semaforización al " + (valor * 100) + "%)");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> lblIndiceActual.setText("❌ Error de lectura en Base de Datos"));
            }
        }).start();
    }

    private void configurarEventos() {
        btnGuardarConfig.addActionListener(e -> {
            // 1. Bloqueo estricto de seguridad
            if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
                JOptionPane.showMessageDialog(this, "⛔ ACCESO DENEGADO: El cambio de algoritmos es exclusivo del Administrador del Sistema.", "Seguridad", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String entrada = txtNuevoIndice.getText().trim();

            // 2. Validación de completitud
            if (entrada.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ No puedes dejar el parámetro vacío.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 3. Validación de tipo de dato (evitar caída del sistema)
                double nuevoValor = Double.parseDouble(entrada);

                // 4. Validación de la lógica del negocio
                if (nuevoValor <= 0.0 || nuevoValor >= 1.0) {
                    JOptionPane.showMessageDialog(this, "❌ LÓGICA INVÁLIDA: El índice es una proporción. Debe estar entre 0.01 y 0.99", "Error Algorítmico", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 5. Confirmación para acciones que afectan todo el sistema
                int confirmacion = JOptionPane.showConfirmDialog(this, 
                    "⚠️ Estás a punto de alterar la sensibilidad de disponibilidad para TODOS los planteles.\n¿Confirmas el cambio a " + nuevoValor + "?",
                    "Modificación Crítica", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirmacion == JOptionPane.YES_OPTION) {
                    btnGuardarConfig.setEnabled(false);

                    // 6. Ejecución Asíncrona para proteger la UI
                    new Thread(() -> {
                        boolean exito = configuracionService.actualizarIndiceCritico(nuevoValor);
                        SwingUtilities.invokeLater(() -> {
                            if (exito) {
                                JOptionPane.showMessageDialog(this, "✅ Parámetro actualizado en MySQL. Cambios reflejados inmediatamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                                txtNuevoIndice.setText("");
                                actualizarVisorIndiceUI();
                            } else {
                                JOptionPane.showMessageDialog(this, "❌ Fallo al escribir en la base de datos.", "Error SQL", JOptionPane.ERROR_MESSAGE);
                            }
                            btnGuardarConfig.setEnabled(true);
                        });
                    }).start();
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❌ FORMATO INCORRECTO: Usa números decimales con punto (Ejemplo: 0.65). No uses letras ni comas.", "Error de Entrada", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}