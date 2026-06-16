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
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.RecursoMaestro;
import com.stocke.model.TipoRecurso;
import com.stocke.service.CatalogoRecursoService;

public class PanelRecursosMaestros extends JPanel {
    private JTable tablaMaestros;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombre, txtDescripcion;
    private JComboBox<String> cmbTipoRecurso;
    private JCheckBox chkEsIndividual;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    
    private CatalogoRecursoService catalogoService;
    private int idMaestroSeleccionado = -1;
    private Map<String, Integer> mapaTiposRecurso = new HashMap<>();

    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    
    private final Color COLOR_BOTON_ACCION = new Color(13, 110, 253);
    private final Color COLOR_BOTON_PELIGRO = new Color(220, 53, 69);
    private final Color COLOR_BOTON_SECUNDARIO = new Color(108, 117, 125);

    public PanelRecursosMaestros() {
        this.catalogoService = new CatalogoRecursoService();
        
        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- TABLA MAESTRA ---
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(COLOR_PANEL);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTituloTabla = new JLabel("Catálogo de Plantillas de Recursos");
        lblTituloTabla.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloTabla.setForeground(COLOR_TEXTO);
        lblTituloTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panelTabla.add(lblTituloTabla, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre", "Descripción", "Tipo Recurso", "¿Individual?"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        tablaMaestros = new JTable(modeloTabla);
        tablaMaestros.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaMaestros.setRowHeight(30);
        tablaMaestros.setBackground(COLOR_PANEL);
        tablaMaestros.setForeground(COLOR_TEXTO);
        tablaMaestros.setGridColor(COLOR_BORDE);
        tablaMaestros.setSelectionBackground(new Color(13, 110, 253, 100)); 
        tablaMaestros.setSelectionForeground(Color.WHITE);
        
        tablaMaestros.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
        
        tablaMaestros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaMaestros.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaMaestros.getSelectedRow() != -1) {
                cargarDatosEnFormulario();
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaMaestros);
        scrollTabla.getViewport().setBackground(COLOR_PANEL);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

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

        JLabel lblTituloForm = new JLabel("Detalles del Recurso");
        lblTituloForm.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloForm.setForeground(COLOR_TEXTO);
        gbc.gridy = 0; panelFormulario.add(lblTituloForm, gbc);

        Font fontInput = new Font("Segoe UI", Font.PLAIN, 14);
        
        JLabel lblNombre = new JLabel("Nombre del Recurso (Ej. Silla Plegable):"); lblNombre.setForeground(COLOR_TEXTO);
        gbc.gridy = 1; gbc.insets = new Insets(10, 0, 5, 0); panelFormulario.add(lblNombre, gbc);
        txtNombre = crearInputOscuro(fontInput);
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 15, 0); panelFormulario.add(txtNombre, gbc);

        JLabel lblDescripcion = new JLabel("Descripción Breve:"); lblDescripcion.setForeground(COLOR_TEXTO);
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 5, 0); panelFormulario.add(lblDescripcion, gbc);
        txtDescripcion = crearInputOscuro(fontInput);
        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 15, 0); panelFormulario.add(txtDescripcion, gbc);

        JLabel lblTipo = new JLabel("Categoría / Tipo de Recurso:"); lblTipo.setForeground(COLOR_TEXTO);
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 5, 0); panelFormulario.add(lblTipo, gbc);
        
        cmbTipoRecurso = new JComboBox<>();
        cmbTipoRecurso.setFont(fontInput); 
        cmbTipoRecurso.setBackground(COLOR_INPUT_BG); 
        cmbTipoRecurso.setForeground(COLOR_TEXTO);
        cmbTipoRecurso.setUI(new BasicComboBoxUI());
        cmbTipoRecurso.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        cmbTipoRecurso.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? COLOR_BOTON_ACCION : COLOR_INPUT_BG);
                c.setForeground(isSelected ? Color.WHITE : COLOR_TEXTO);
                return c;
            }
        });
        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 15, 0); panelFormulario.add(cmbTipoRecurso, gbc);

        chkEsIndividual = new JCheckBox("Control Individual (No. de Serie)");
        chkEsIndividual.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chkEsIndividual.setBackground(COLOR_PANEL);
        chkEsIndividual.setForeground(new Color(255, 193, 7)); 
        chkEsIndividual.setFocusPainted(false);
        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 25, 0); panelFormulario.add(chkEsIndividual, gbc);

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setBackground(COLOR_PANEL);
        
        btnGuardar = crearBoton("Registrar", COLOR_BOTON_ACCION);
        btnActualizar = crearBoton("Modificar", COLOR_BOTON_ACCION);
        btnEliminar = crearBoton("Dar de Baja", COLOR_BOTON_PELIGRO);
        btnLimpiar = crearBoton("Limpiar Form", COLOR_BOTON_SECUNDARIO);

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridy = 8; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.SOUTH;
        panelFormulario.add(panelBotones, gbc);

        add(panelTabla, BorderLayout.CENTER);
        add(panelFormulario, BorderLayout.EAST);

        cargarTiposDeRecurso(); 
        asignarEventos();
        refrescarTabla();
    }

    private JTextField crearInputOscuro(Font font) {
        JTextField txt = new JTextField();
        txt.setFont(font); txt.setBackground(COLOR_INPUT_BG); txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(Color.WHITE);
        txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDE), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return txt;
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

    public void cargarTiposDeRecurso() {
        cmbTipoRecurso.removeAllItems();
        mapaTiposRecurso.clear();
        try {
            List<TipoRecurso> tipos = catalogoService.listarTiposRecurso(); 
            if (tipos != null) {
                for (TipoRecurso tr : tipos) {
                    cmbTipoRecurso.addItem(tr.getNombre());
                    mapaTiposRecurso.put(tr.getNombre(), tr.getIdTipoRecurso());
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar Tipos de Recurso: " + e.getMessage());
        }
    }

    private void asignarEventos() {
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        
        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String desc = txtDescripcion.getText().trim();
            String tipoSeleccionado = (String) cmbTipoRecurso.getSelectedItem();
            boolean esIndiv = chkEsIndividual.isSelected();

            if (nombre.isEmpty() || tipoSeleccionado == null) {
                JOptionPane.showMessageDialog(this, "⚠️ El nombre y la categoría son obligatorios.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idTipo = mapaTiposRecurso.get(tipoSeleccionado);
            if (catalogoService.registrarRecursoMaestro(nombre, desc, idTipo, esIndiv)) {
                JOptionPane.showMessageDialog(this, "✅ Plantilla registrada correctamente.");
                refrescarTabla(); limpiarFormulario();
            }
        });

        btnActualizar.addActionListener(e -> {
            if (idMaestroSeleccionado == -1) {
                JOptionPane.showMessageDialog(this, "⚠️ Selecciona un recurso de la tabla primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String nombre = txtNombre.getText().trim();
            String desc = txtDescripcion.getText().trim();
            String tipoSeleccionado = (String) cmbTipoRecurso.getSelectedItem();
            boolean esIndiv = chkEsIndividual.isSelected();

            if (nombre.isEmpty() || tipoSeleccionado == null) {
                return;
            }

            int idTipo = mapaTiposRecurso.get(tipoSeleccionado);
            if (catalogoService.modificarRecursoMaestro(idMaestroSeleccionado, nombre, desc, idTipo, esIndiv)) {
                JOptionPane.showMessageDialog(this, "✅ Plantilla actualizada.");
                refrescarTabla(); limpiarFormulario();
            }
        });

        btnEliminar.addActionListener(e -> {
            if (idMaestroSeleccionado == -1) return;
            int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar plantilla del catálogo?", "Confirmación", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (catalogoService.eliminarRecursoMaestro(idMaestroSeleccionado)) {
                    JOptionPane.showMessageDialog(this, "🗑️ Plantilla eliminada.");
                    refrescarTabla(); limpiarFormulario();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Bloqueado por integridad referencial.", "Error SQL", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0); 
        List<RecursoMaestro> lista = catalogoService.listarTodosMaestros(); 
        if (lista != null) {
            for (RecursoMaestro rm : lista) {
                String tipoSerie = rm.isEsIndividual() ? "SÍ (Con Serie)" : "NO (A granel)";
                String nombreTipo = "Desconocido";
                for (Map.Entry<String, Integer> entry : mapaTiposRecurso.entrySet()) {
                    if (entry.getValue() == rm.getIdTipoRecurso()) {
                        nombreTipo = entry.getKey();
                        break;
                    }
                }
                modeloTabla.addRow(new Object[]{rm.getIdRecursoMaestro(), rm.getNombre(), rm.getDescripcion(), nombreTipo, tipoSerie});
            }
        }
    }

    private void cargarDatosEnFormulario() {
        int fila = tablaMaestros.getSelectedRow();
        idMaestroSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        txtDescripcion.setText((String) modeloTabla.getValueAt(fila, 2));
        cmbTipoRecurso.setSelectedItem((String) modeloTabla.getValueAt(fila, 3));
        chkEsIndividual.setSelected(((String) modeloTabla.getValueAt(fila, 4)).startsWith("SÍ"));
    }

    private void limpiarFormulario() {
        idMaestroSeleccionado = -1;
        tablaMaestros.clearSelection();
        txtNombre.setText(""); txtDescripcion.setText("");
        if(cmbTipoRecurso.getItemCount() > 0) cmbTipoRecurso.setSelectedIndex(0);
        chkEsIndividual.setSelected(false);
    }
}