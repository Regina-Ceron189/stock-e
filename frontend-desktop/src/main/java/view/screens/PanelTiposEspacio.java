// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component; // Importación crítica corregida
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.TipoEspacio;
import com.stocke.service.TipoEspacioService; // Tu servicio de infraestructura real

public class PanelTiposEspacio extends JPanel {
    private JTable tablaEspacios;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombre;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    
    // Vinculación estricta y exclusiva a tu servicio de espacios
    private TipoEspacioService tipoEspacioService;
    private int idEspacioSeleccionado = -1;

    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    
    private final Color COLOR_BOTON_ACCION = new Color(13, 110, 253);
    private final Color COLOR_BOTON_PELIGRO = new Color(220, 53, 69);
    private final Color COLOR_BOTON_SECUNDARIO = new Color(108, 117, 125);

    public PanelTiposEspacio() {
        this.tipoEspacioService = new TipoEspacioService();
        
        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- TABLA ---
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(COLOR_PANEL);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTituloTabla = new JLabel("Tipos de Espacio de Infraestructura");
        lblTituloTabla.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloTabla.setForeground(COLOR_TEXTO);
        lblTituloTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panelTabla.add(lblTituloTabla, BorderLayout.NORTH);

        String[] columnas = {"ID Tipo Espacio", "Nombre del Tipo de Espacio"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaEspacios = new JTable(modeloTabla);
        tablaEspacios.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaEspacios.setRowHeight(30);
        tablaEspacios.setBackground(COLOR_PANEL);
        tablaEspacios.setForeground(COLOR_TEXTO);
        tablaEspacios.setGridColor(COLOR_BORDE);
        tablaEspacios.setSelectionBackground(new Color(13, 110, 253, 100));
        tablaEspacios.setSelectionForeground(Color.WHITE);

        tablaEspacios.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                header.setBackground(new Color(40, 40, 40));
                header.setForeground(Color.WHITE);
                header.setFont(new Font("Segoe UI", Font.BOLD, 14));
                header.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
                header.setHorizontalAlignment(JLabel.CENTER);
                return header;
            }
        });

        tablaEspacios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEspacios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaEspacios.getSelectedRow() != -1) {
                cargarDatosFormulario();
            }
        });

        JScrollPane scroll = new JScrollPane(tablaEspacios);
        scroll.getViewport().setBackground(COLOR_PANEL);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        panelTabla.add(scroll, BorderLayout.CENTER);

        // --- FORMULARIO ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(COLOR_PANEL);
        panelFormulario.setPreferredSize(new Dimension(380, 0));
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 15, 0);
        gbc.gridx = 0; gbc.weightx = 1.0;

        JLabel lblTituloForm = new JLabel("Gestión de Tipo de Espacio");
        lblTituloForm.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloForm.setForeground(COLOR_TEXTO);
        gbc.gridy = 0; panelFormulario.add(lblTituloForm, gbc);

        JLabel lblNombre = new JLabel("Nombre del Tipo (Ej. Aula Magna):");
        lblNombre.setForeground(COLOR_TEXTO);
        gbc.gridy = 1; gbc.insets = new Insets(10, 0, 5, 0); panelFormulario.add(lblNombre, gbc);

        txtNombre = new JTextField();
        txtNombre.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtNombre.setBackground(COLOR_INPUT_BG);
        txtNombre.setForeground(COLOR_TEXTO);
        txtNombre.setCaretColor(Color.WHITE);
        txtNombre.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDE), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 25, 0); panelFormulario.add(txtNombre, gbc);

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setBackground(COLOR_PANEL);

        btnGuardar = crearBoton("Registrar", COLOR_BOTON_ACCION);
        btnActualizar = crearBoton("Modificar", COLOR_BOTON_ACCION);
        btnEliminar = crearBoton("Eliminar", COLOR_BOTON_PELIGRO);
        btnLimpiar = crearBoton("Limpiar", COLOR_BOTON_SECUNDARIO);

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridy = 3; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.SOUTH;
        panelFormulario.add(panelBotones, gbc);

        add(panelTabla, BorderLayout.CENTER);
        add(panelFormulario, BorderLayout.EAST);

        asignarEventos();
        refrescarTabla();
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g); g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12)); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void asignarEventos() {
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ El nombre no puede ir vacío.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tipoEspacioService.registrarTipoEspacio(nombre)) {
                JOptionPane.showMessageDialog(this, "✅ Tipo de espacio guardado con éxito.");
                refrescarTabla(); limpiarFormulario();
            }
        });

        btnActualizar.addActionListener(e -> {
            if (idEspacioSeleccionado == -1) return;
            String nombre = txtNombre.getText().trim();
            if (!nombre.isEmpty() && tipoEspacioService.modificarTipoEspacio(idEspacioSeleccionado, nombre)) {
                JOptionPane.showMessageDialog(this, "✅ Tipo de espacio modificado.");
                refrescarTabla(); limpiarFormulario();
            }
        });

        btnEliminar.addActionListener(e -> {
            if (idEspacioSeleccionado == -1) return;
            int opc = JOptionPane.showConfirmDialog(this, "¿Eliminar este tipo de espacio físico de la base de datos?", "Alerta", JOptionPane.YES_NO_OPTION);
            if (opc == JOptionPane.YES_OPTION) {
                if (tipoEspacioService.eliminarTipoEspacio(idEspacioSeleccionado)) {
                    JOptionPane.showMessageDialog(this, "🗑️ Registro eliminado de la base de datos.");
                    refrescarTabla(); limpiarFormulario();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Error: Restricción SQL activa. No se puede eliminar si hay aulas físicas activas mapeadas a este tipo.", "Error de Integridad", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        List<TipoEspacio> lista = tipoEspacioService.listarTiposEspacio();
        if (lista != null) {
            for (TipoEspacio te : lista) {
                modeloTabla.addRow(new Object[]{te.getIdTipoEspacio(), te.getNombre()});
            }
        }
    }

    private void cargarDatosFormulario() {
        int fila = tablaEspacios.getSelectedRow();
        idEspacioSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
    }

    private void limpiarFormulario() {
        idEspacioSeleccionado = -1;
        tablaEspacios.clearSelection();
        txtNombre.setText("");
    }
}