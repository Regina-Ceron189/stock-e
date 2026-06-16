// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.Espacio;
import com.stocke.model.TipoEspacio;
import com.stocke.service.EspacioService;
import com.stocke.service.TipoEspacioService;

public class PanelGestionEspacios extends JPanel {

    private EspacioService espacioService = new EspacioService();
    private TipoEspacioService tipoEspacioService = new TipoEspacioService();

    private JTextField txtNombre;
    private JTextField txtCupo;
    private JButton btnAsignarRecursos;
    private JComboBox<String> comboTipoEspacio;
    private JTable tablaEspacios;
    private DefaultTableModel modeloTabla;
    private Map<String, Integer> mapaTipos = new HashMap<>();

    // Paleta Dark Mode Profesional (Igual a la de tu PanelGestionUsuarios)
    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    private final Color COLOR_BOTON_ACCION = new Color(13, 110, 253);

    public PanelGestionEspacios() {
        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        inicializarComponentes();
        cargarComboTipos();
        cargarTabla();
    }

    private void inicializarComponentes() {
        // --- PANEL IZQUIERDO: FORMULARIO ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(COLOR_PANEL);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        panelFormulario.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;

        JLabel lblTituloForm = new JLabel("Registrar Nuevo Espacio");
        lblTituloForm.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloForm.setForeground(COLOR_TEXTO);
        panelFormulario.add(lblTituloForm, gbc);

        gbc.gridy++;
        JLabel lblNombre = new JLabel("Nombre (Ej. Aula 101):");
        lblNombre.setForeground(COLOR_TEXTO);
        panelFormulario.add(lblNombre, gbc);

        gbc.gridy++;
        txtNombre = crearInputOscuro();
        panelFormulario.add(txtNombre, gbc);

        gbc.gridy++;
        JLabel lblCupo = new JLabel("Cupo de Alumnos:");
        lblCupo.setForeground(COLOR_TEXTO);
        panelFormulario.add(lblCupo, gbc);

        gbc.gridy++;
        txtCupo = crearInputOscuro();
        panelFormulario.add(txtCupo, gbc);

        gbc.gridy++;
        JLabel lblTipo = new JLabel("Tipo de Espacio:");
        lblTipo.setForeground(COLOR_TEXTO);
        panelFormulario.add(lblTipo, gbc);

        gbc.gridy++;
        comboTipoEspacio = new JComboBox<>();
        comboTipoEspacio.setBackground(COLOR_INPUT_BG);
        comboTipoEspacio.setForeground(COLOR_TEXTO);
        panelFormulario.add(comboTipoEspacio, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(30, 10, 10, 10);
        JButton btnGuardar = crearBoton("Guardar Espacio", COLOR_BOTON_ACCION);
        btnGuardar.addActionListener(e -> guardarEspacio());
        panelFormulario.add(btnGuardar, gbc);

        gbc.gridy++; gbc.weighty = 1.0;
        panelFormulario.add(new JLabel(""), gbc);

        // --- PANEL DERECHO: TABLA ---
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(COLOR_PANEL);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTituloTabla = new JLabel("Espacios del Plantel");
        lblTituloTabla.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloTabla.setForeground(COLOR_TEXTO);
        lblTituloTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panelTabla.add(lblTituloTabla, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{"ID", "Nombre", "Cupo", "ID Tipo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaEspacios = new JTable(modeloTabla);
        tablaEspacios.setBackground(COLOR_PANEL);
        tablaEspacios.setForeground(COLOR_TEXTO);
        tablaEspacios.setRowHeight(30);
        tablaEspacios.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                header.setBackground(new Color(40, 40, 40));
                header.setForeground(Color.WHITE);
                return header;
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaEspacios);
        scrollTabla.getViewport().setBackground(COLOR_PANEL);
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        JPanel panelInferiorTabla = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        panelInferiorTabla.setBackground(COLOR_PANEL);
        
        btnAsignarRecursos = crearBoton("Asignar Recursos al Espacio", new Color(25, 135, 84)); // Verde para diferenciarlo
        
        btnAsignarRecursos.addActionListener(e -> abrirAsignacionRecursos());
        
        panelInferiorTabla.add(btnAsignarRecursos);
        
        panelTabla.add(panelInferiorTabla, BorderLayout.SOUTH);

        add(panelFormulario, BorderLayout.WEST);
        add(panelTabla, BorderLayout.CENTER);
    }

    private JTextField crearInputOscuro() {
        JTextField txt = new JTextField();
        txt.setBackground(COLOR_INPUT_BG);
        txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(Color.WHITE);
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE), 
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return txt;
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void cargarComboTipos() {
        comboTipoEspacio.removeAllItems();
        mapaTipos.clear();
        List<TipoEspacio> tipos = tipoEspacioService.listarTiposEspacio(); 
        if (tipos != null) {
            for (TipoEspacio t : tipos) {
                comboTipoEspacio.addItem(t.getNombre());
                mapaTipos.put(t.getNombre(), t.getIdTipoEspacio());
            }
        }
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Espacio> lista = espacioService.obtenerTodosPorPlantel();
        if (lista != null) {
            for (Espacio e : lista) {
                modeloTabla.addRow(new Object[]{e.getIdEspacio(), e.getNombre(), e.getCupoAlumnos(), e.getIdTipoEspacio()});
            }
        }
    }

    private void guardarEspacio() {
        String nombre = txtNombre.getText().trim();
        String cupoTexto = txtCupo.getText().trim();
        String tipoSeleccionado = (String) comboTipoEspacio.getSelectedItem();

        if (nombre.isEmpty() || cupoTexto.isEmpty() || tipoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int cupo = Integer.parseInt(cupoTexto);
            if (cupo <= 0) {
                JOptionPane.showMessageDialog(this, "El cupo debe ser mayor a 0.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }
int idTipoEspacio = mapaTipos.get(tipoSeleccionado);

// 1. Guardamos la respuesta en un 'int' en lugar de un 'boolean'
int idGenerado = espacioService.registrarEspacio(nombre, cupo, idTipoEspacio);

// 2. Evaluamos si el número es mayor a 0 (lo que significa que sí se creó)
if (idGenerado > 0) {
    JOptionPane.showMessageDialog(this, "✅ Espacio registrado con éxito.");
    txtNombre.setText("");
    txtCupo.setText("");
    cargarTabla(); 
} else {
    JOptionPane.showMessageDialog(this, "❌ Error al registrar.", "Error", JOptionPane.ERROR_MESSAGE);
}
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "❌ El cupo debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirAsignacionRecursos() {
        int filaSeleccionada = tablaEspacios.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un espacio de la tabla primero.", "Operación Inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Extraemos los datos del espacio seleccionado
        int idEspacio = (int) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreEspacio = (String) modeloTabla.getValueAt(filaSeleccionada, 1);

        // Abrimos el JDialog (bloquea la ventana de atrás gracias al "true")
        DialogoAsignarRecursos dialogo = new DialogoAsignarRecursos(idEspacio, nombreEspacio);
        dialogo.setVisible(true);
    }
}