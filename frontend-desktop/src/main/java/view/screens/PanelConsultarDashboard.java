// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.stocke.config.DatabaseConnection;

public class PanelConsultarDashboard extends JPanel {

    private JComboBox<ItemEspacio> comboEspacios;
    private JComboBox<ItemRecurso> comboRecursos;
    private JPanel panelSemaforoGrafico;
    private JLabel lblDetallesIndice;
    private JLabel lblStatusTexto;

    private Color colorSemaforoActual = Color.DARK_GRAY;

    public PanelConsultarDashboard() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(18, 18, 18));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // --- PANEL SUPERIOR: Filtros ---
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        panelFiltros.setBackground(new Color(18, 18, 18));

        comboEspacios = new JComboBox<>();
        comboRecursos = new JComboBox<>();
        JButton btnConsultar = new JButton("Evaluar Disponibilidad");

        estilizarCombo(comboEspacios);
        estilizarCombo(comboRecursos);
        
        btnConsultar.setBackground(new Color(41, 121, 255));
        btnConsultar.setForeground(Color.WHITE);
        btnConsultar.setFocusPainted(false);

        panelFiltros.add(new JLabel("<html><font color='white'>Espacio:</font></html>"));
        panelFiltros.add(comboEspacios);
        panelFiltros.add(new JLabel("<html><font color='white'>Recurso Autorizado:</font></html>"));
        panelFiltros.add(comboRecursos);
        panelFiltros.add(btnConsultar);

        add(panelFiltros, BorderLayout.NORTH);

        // --- PANEL CENTRAL: Semáforo y Resultados ---
        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(new Color(18, 18, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        panelSemaforoGrafico = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(new Color(40, 40, 40));
                g2.fillRoundRect(10, 10, 120, 120, 20, 20);
                
                g2.setColor(colorSemaforoActual);
                g2.fillOval(35, 35, 70, 70);
                
                if(colorSemaforoActual != Color.DARK_GRAY) {
                    g2.setColor(new Color(255, 255, 255, 80));
                    g2.fillOval(45, 40, 30, 20);
                }
            }
        };
        panelSemaforoGrafico.setPreferredSize(new Dimension(140, 140));
        panelSemaforoGrafico.setBackground(new Color(18, 18, 18));

        gbc.gridx = 0; gbc.gridy = 0;
        panelCentral.add(panelSemaforoGrafico, gbc);

        JPanel panelTextos = new JPanel();
        panelTextos.setLayout(new BoxLayout(panelTextos, BoxLayout.Y_AXIS));
        panelTextos.setBackground(new Color(18, 18, 18));

        lblStatusTexto = new JLabel("Esperando consulta...");
        lblStatusTexto.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblStatusTexto.setForeground(Color.WHITE);

        lblDetallesIndice = new JLabel("Seleccione un espacio y un recurso.");
        lblDetallesIndice.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblDetallesIndice.setForeground(new Color(180, 180, 180));

        panelTextos.add(lblStatusTexto);
        panelTextos.add(Box.createVerticalStrut(10));
        panelTextos.add(lblDetallesIndice);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panelCentral.add(panelTextos, gbc);

        add(panelCentral, BorderLayout.CENTER);

        // --- EVENTOS ---
        comboEspacios.addActionListener(e -> cargarRecursosDelEspacio());
        btnConsultar.addActionListener(e -> calcularYMostrarSemaforo());

        cargarEspaciosDesdeBD();
    }

    private void estilizarCombo(JComboBox<?> combo) {
        combo.setPreferredSize(new Dimension(200, 30));
        combo.setBackground(new Color(45, 45, 45));
        combo.setForeground(Color.WHITE);
        combo.setOpaque(true);
        combo.setFocusable(true);
        combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                java.awt.Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? new Color(13, 110, 253) : new Color(45, 45, 45));
                c.setForeground(Color.WHITE);
                return c;
            }
        });
    }

    // ==========================================
    // EXTRACCIÓN REAL A LA BASE DE DATOS
    // ==========================================

    private void cargarEspaciosDesdeBD() {
        if(comboEspacios.getActionListeners().length > 0) {
            comboEspacios.removeActionListener(comboEspacios.getActionListeners()[0]); 
        }
        comboEspacios.removeAllItems();

        String sql = "SELECT idEspacio, nombre FROM espacio ORDER BY nombre ASC";

        try (Connection con = DatabaseConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                comboEspacios.addItem(new ItemEspacio(rs.getInt("idEspacio"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        comboEspacios.addActionListener(e -> cargarRecursosDelEspacio());
        if (comboRecursos.getItemCount() > 0) {
            comboRecursos.setSelectedIndex(0);
        }
    }

    private void cargarRecursosDelEspacio() {
        comboRecursos.removeAllItems();
        ItemEspacio espacioSel = (ItemEspacio) comboEspacios.getSelectedItem();
        if (espacioSel == null) return;

        // Lee únicamente los recursos que la tabla espacio_recurso_permitido autoriza para este espacio
        String sql = "SELECT rm.idRecursoMaestro, rm.nombre, rm.esIndividual " +
                     "FROM recursomaestro rm " +
                     "INNER JOIN espacio_recurso_permitido erp ON rm.idRecursoMaestro = erp.idRecursoMaestro " +
                     "WHERE erp.idEspacio = ? ORDER BY rm.nombre ASC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, espacioSel.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    comboRecursos.addItem(new ItemRecurso(
                        rs.getInt("idRecursoMaestro"), 
                        rs.getString("nombre"), 
                        rs.getBoolean("esIndividual")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void calcularYMostrarSemaforo() {
        ItemEspacio espacioSel = (ItemEspacio) comboEspacios.getSelectedItem();
        ItemRecurso recursoSel = (ItemRecurso) comboRecursos.getSelectedItem();

        if (espacioSel == null || recursoSel == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un espacio y un recurso.");
            return;
        }

        int cupoAlumnos = 0;
        int cantidadActivos = 0;
        double indiceCritico = 0.6; // Valor por defecto en caso de fallo

        try (Connection con = DatabaseConnection.getConnection()) {
            
            // 1. Obtener el cupo de alumnos
            String sqlCupo = "SELECT cupoAlumnos FROM espacio WHERE idEspacio = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlCupo)) {
                ps.setInt(1, espacioSel.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) cupoAlumnos = rs.getInt("cupoAlumnos");
                }
            }

            // 2. Contar instancias físicas en estado "Activo" (idEstado = 1)
            String sqlRecursos = "SELECT COUNT(idInstancia) AS activos FROM recursoInstancia " +
                                 "WHERE idEspacio = ? AND idRecursoMaestro = ? AND idEstado = 1";
            try (PreparedStatement ps = con.prepareStatement(sqlRecursos)) {
                ps.setInt(1, espacioSel.getId());
                ps.setInt(2, recursoSel.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) cantidadActivos = rs.getInt("activos");
                }
            }

            // 3. Extraer el parámetro de Índice Crítico dinámicamente de la configuración
            String sqlConfig = "SELECT valor FROM configuracion WHERE clave = 'INDICE_CRITICO'";
            try (PreparedStatement ps = con.prepareStatement(sqlConfig);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) indiceCritico = rs.getDouble("valor");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            lblStatusTexto.setText("ERROR DE BD");
            colorSemaforoActual = Color.DARK_GRAY;
            panelSemaforoGrafico.repaint();
            return;
        }

        double indice = 0.0;

        // Evaluación algorítmica considerando si el recurso es de uso individual o colectivo
        if (recursoSel.isEsIndividual()) {
            if (cupoAlumnos == 0) {
                lblStatusTexto.setText("ERROR: SIN CUPO");
                lblDetallesIndice.setText("No se puede dividir entre 0 alumnos.");
                return;
            }
            indice = (double) cantidadActivos / cupoAlumnos;
        } else {
            // Recursos compartidos (ej. 1 proyector para todo el salón)
            indice = (cantidadActivos >= 1) ? 1.0 : 0.0; 
        }

        // Lógica de Semáforo
        if (indice >= 1.0) {
            colorSemaforoActual = new Color(46, 204, 113); // Verde
            lblStatusTexto.setText("ÓPTIMO");
        } else if (indice >= indiceCritico) {
            colorSemaforoActual = new Color(241, 196, 15); // Amarillo
            lblStatusTexto.setText("PRECAUCIÓN");
        } else {
            colorSemaforoActual = new Color(231, 76, 60); // Rojo
            lblStatusTexto.setText("CRÍTICO");
        }

        String tipoUso = recursoSel.isEsIndividual() ? "Uso por Alumno" : "Uso Compartido";
        String detalle = String.format("<html>Índice de Disponibilidad: <b>%.2f</b> <br>Físicos Activos: %d <br>Cupo: %d <br><i>%s</i></html>", 
                                        indice, cantidadActivos, cupoAlumnos, tipoUso);
        lblDetallesIndice.setText(detalle);
        panelSemaforoGrafico.repaint();
    }

    // ==========================================
    // CLASES INTERNAS (Data Models para los ComboBox)
    // ==========================================
    class ItemEspacio {
        private int id;
        private String nombre;
        public ItemEspacio(int id, String nombre) { this.id = id; this.nombre = nombre; }
        public int getId() { return id; }
        @Override public String toString() { return nombre; }
    }

    class ItemRecurso {
        private int id;
        private String nombre;
        private boolean esIndividual;
        public ItemRecurso(int id, String nombre, boolean esIndividual) {
            this.id = id; this.nombre = nombre; this.esIndividual = esIndividual;
        }
        public int getId() { return id; }
        public boolean isEsIndividual() { return esIndividual; }
        @Override public String toString() { return nombre; }
    }
}