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
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ItemEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.RecursoMaestro;
import com.stocke.model.TipoRecurso;
import com.stocke.service.CatalogoRecursoService;
import com.stocke.service.EspacioService;

public class DialogoAsignarRecursos extends JDialog {

    private final int idEspacioActual;
    private final String nombreEspacioActual;

    // Componentes del Panel Izquierdo (Catálogo)
    private JComboBox<String> comboTiposRecurso;
    private JTable tablaCatalogoMaestro;
    private DefaultTableModel modeloCatalogo;

    // Componentes del Panel Derecho (Permitidos en el Espacio)
    private JTable tablaRecursosPermitidos;
    private DefaultTableModel modeloPermitidos;

    // Servicios del Sistema
    private final CatalogoRecursoService catalogoService;
    private final EspacioService espacioService;
    private Map<String, Integer> mapaTiposRecurso = new HashMap<>();

    // Paleta de colores institucional (Modo Oscuro Eficiente)
    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    private final Color COLOR_VERDE_ACCION = new Color(25, 135, 84);
    private final Color COLOR_ROJO_ACCION = new Color(220, 53, 69);

    public DialogoAsignarRecursos(int idEspacio, String nombreEspacio) {
        this.idEspacioActual = idEspacio;
        this.nombreEspacioActual = nombreEspacio;
        
        this.catalogoService = new CatalogoRecursoService();
        this.espacioService = new EspacioService();

        setTitle("Definición de Recursos Permitidos - " + nombreEspacio);
        setSize(950, 550); // Ventana más ancha para la distribución en paralelo
        setLocationRelativeTo(null); 
        setModal(true); 
        setResizable(false);
        getContentPane().setBackground(COLOR_FONDO);

        inicializarUI();
        cargarTiposDeRecurso();
        if (comboTiposRecurso.getItemCount() > 0) {
            comboTiposRecurso.setSelectedIndex(0);
            String tipoSeleccionado = (String) comboTiposRecurso.getItemAt(0);
            Integer idTipo = mapaTiposRecurso.get(tipoSeleccionado);
            if (idTipo != null) {
                cargarCatalogoMaestro(idTipo);
            }
        }
        actualizarTablaPermitidos();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(15, 15));
        ((JPanel)getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- ENCABEZADO SUPERIOR ---
        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.setBackground(COLOR_FONDO);
        
        JLabel lblTitulo = new JLabel("Configuración de Perfil: " + nombreEspacioActual);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO);
        
        JLabel lblSubtitulo = new JLabel("Defina qué tipos de recursos está autorizado a contener y gestionar este espacio educativo.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(160, 160, 160));
        
        panelNorte.add(lblTitulo, BorderLayout.NORTH);
        panelNorte.add(lblSubtitulo, BorderLayout.SOUTH);
        add(panelNorte, BorderLayout.NORTH);

        // --- PANEL CENTRAL DIVIDIDO (GRID DE 1 FILA Y 2 COLUMNAS) ---
        JPanel panelCentralMuestras = new JPanel(new GridLayout(1, 2, 20, 0));
        panelCentralMuestras.setBackground(COLOR_FONDO);

        // ==========================================
        // 1. SUBPANEL IZQUIERDO: CATÁLOGO MAESTRO
        // ==========================================
        JPanel panelIzquierdo = new JPanel(new BorderLayout(10, 10));
        panelIzquierdo.setBackground(COLOR_PANEL);
        panelIzquierdo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JPanel panelFiltroCombo = new JPanel(new BorderLayout(5, 5));
        panelFiltroCombo.setBackground(COLOR_PANEL);
        JLabel lblFiltro = new JLabel("Filtrar Catálogo por Categoría:");
        lblFiltro.setForeground(COLOR_TEXTO);
        lblFiltro.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        comboTiposRecurso = new JComboBox<>();
        comboTiposRecurso.setBackground(COLOR_INPUT_BG);
        comboTiposRecurso.setForeground(COLOR_TEXTO);
        comboTiposRecurso.setOpaque(true);
        comboTiposRecurso.setPreferredSize(new Dimension(0, 30));
        comboTiposRecurso.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                java.awt.Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? new Color(13, 110, 253) : COLOR_INPUT_BG);
                c.setForeground(COLOR_TEXTO);
                return c;
            }
        });
        comboTiposRecurso.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String tipoSeleccionado = (String) e.getItem();
                Integer idTipo = mapaTiposRecurso.get(tipoSeleccionado);
                if (idTipo != null) {
                    cargarCatalogoMaestro(idTipo);
                }
            }
        });
        panelFiltroCombo.add(lblFiltro, BorderLayout.NORTH);
        panelFiltroCombo.add(comboTiposRecurso, BorderLayout.CENTER);
        panelIzquierdo.add(panelFiltroCombo, BorderLayout.NORTH);

        modeloCatalogo = new DefaultTableModel(new String[]{"ID", "Recurso Disponible", "Descripción"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCatalogoMaestro = new JTable(modeloCatalogo);
        configurarEstiloTabla(tablaCatalogoMaestro);
        JScrollPane scrollCatalogo = new JScrollPane(tablaCatalogoMaestro);
        scrollCatalogo.getViewport().setBackground(COLOR_PANEL);
        scrollCatalogo.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        panelIzquierdo.add(scrollCatalogo, BorderLayout.CENTER);

        JButton btnAutorizar = crearBoton("Autorizar Recurso ➡️", COLOR_VERDE_ACCION);
        btnAutorizar.addActionListener(e -> ejecutarAutorizacion());
        panelIzquierdo.add(btnAutorizar, BorderLayout.SOUTH);

        // ==========================================
        // 2. SUBPANEL DERECHO: RECURSOS PERMITIDOS
        // ==========================================
        JPanel panelDerecho = new JPanel(new BorderLayout(10, 10));
        panelDerecho.setBackground(COLOR_PANEL);
        panelDerecho.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblPermitidos = new JLabel("Recursos Autorizados en este Espacio:");
        lblPermitidos.setForeground(COLOR_TEXTO);
        lblPermitidos.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPermitidos.setPreferredSize(new Dimension(0, 35)); // Nivelado visualmente con el combo
        panelDerecho.add(lblPermitidos, BorderLayout.NORTH);

        modeloPermitidos = new DefaultTableModel(new String[]{"ID", "Recurso Permitido", "Descripción"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaRecursosPermitidos = new JTable(modeloPermitidos);
        configurarEstiloTabla(tablaRecursosPermitidos);
        JScrollPane scrollPermitidos = new JScrollPane(tablaRecursosPermitidos);
        scrollPermitidos.getViewport().setBackground(COLOR_PANEL);
        scrollPermitidos.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        panelDerecho.add(scrollPermitidos, BorderLayout.CENTER);

        JButton btnRevocar = crearBoton("⬅️ Revocar Autorización", COLOR_ROJO_ACCION);
        btnRevocar.addActionListener(e -> ejecutarRevocacion());
        panelDerecho.add(btnRevocar, BorderLayout.SOUTH);

        // Agregar ambos subpaneles al contenedor central
        panelCentralMuestras.add(panelIzquierdo);
        panelCentralMuestras.add(panelDerecho);
        add(panelCentralMuestras, BorderLayout.CENTER);

        // --- BOTÓN INFERIOR DE SALIDA ---
        JPanel panelSur = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        panelSur.setBackground(COLOR_FONDO);
        JButton btnFinalizar = crearBoton("Finalizar Definición", new Color(13, 110, 253));
        btnFinalizar.setPreferredSize(new Dimension(180, 35));
        btnFinalizar.addActionListener(e -> dispose());
        panelSur.add(btnFinalizar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void configurarEstiloTabla(JTable tabla) {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setBackground(COLOR_PANEL);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setRowHeight(28);
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                header.setBackground(new Color(45, 45, 45));
                header.setForeground(Color.WHITE);
                header.setFont(header.getFont().deriveFont(Font.BOLD));
                return header;
            }
        });
    }

    // --- ACCIONES Y CONSULTAS DE NEGOCIO ---

    private void cargarTiposDeRecurso() {
        comboTiposRecurso.removeAllItems();
        mapaTiposRecurso.clear();
        List<TipoRecurso> tipos = catalogoService.listarTiposRecurso();
        if (tipos != null) {
            for (TipoRecurso t : tipos) {
                comboTiposRecurso.addItem(t.getNombre());
                mapaTiposRecurso.put(t.getNombre(), t.getIdTipoRecurso());
            }
        }
    }

    private void cargarCatalogoMaestro(int idTipoRecurso) {
        modeloCatalogo.setRowCount(0);
        List<RecursoMaestro> recursos = catalogoService.listarRecursosPorTipo(idTipoRecurso);
        if (recursos != null) {
            for (RecursoMaestro rm : recursos) {
                modeloCatalogo.addRow(new Object[]{rm.getIdRecursoMaestro(), rm.getNombre(), rm.getDescripcion()});
            }
        }
    }

    private void actualizarTablaPermitidos() {
        modeloPermitidos.setRowCount(0);
        // Usamos el método puente nativo que ya existe al final de tu archivo EspacioService.java
        List<RecursoMaestro> permitidos = espacioService.obtenerRecursosPermitidosUI(idEspacioActual);
        if (permitidos != null) {
            for (RecursoMaestro rm : permitidos) {
                modeloPermitidos.addRow(new Object[]{rm.getIdRecursoMaestro(), rm.getNombre(), rm.getDescripcion()});
            }
        }
    }

    private void ejecutarAutorizacion() {
        int fila = tablaCatalogoMaestro.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un recurso del catálogo izquierdo para autorizarlo.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idRecursoMaestro = (int) modeloCatalogo.getValueAt(fila, 0);
        String nombreRecurso = (String) modeloCatalogo.getValueAt(fila, 1);

        boolean exito = espacioService.asociarRecursoAEspacio(idEspacioActual, idRecursoMaestro);
        if (exito) {
            actualizarTablaPermitidos();
        } else {
            JOptionPane.showMessageDialog(this, "El recurso '" + nombreRecurso + "' ya se encuentra autorizado en este espacio.", "Información", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void ejecutarRevocacion() {
        int fila = tablaRecursosPermitidos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un recurso de la lista derecha para revocar su autorización.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idRecursoMaestro = (int) modeloPermitidos.getValueAt(fila, 0);
        String nombreRecurso = (String) modeloPermitidos.getValueAt(fila, 1);

        // Intento transaccional con la validación de unidades físicas del backend
        boolean exito = espacioService.desasociarRecursoDEspacio(idEspacioActual, idRecursoMaestro);
        
        if (exito) {
            JOptionPane.showMessageDialog(this, "Autorización revocada con éxito para: " + nombreRecurso, "Cambio Estructural", JOptionPane.INFORMATION_MESSAGE);
            actualizarTablaPermitidos();
        } else {
            // El backend retornó false porque la regla de negocio de inventario detuvo la operación
            JOptionPane.showMessageDialog(this, 
                "⛔ ERROR DE INTEGRIDAD REFERENCIAL:\n\n" +
                "No se puede desautorizar '" + nombreRecurso + "' porque actualmente el espacio\n" +
                "cuenta con unidades físicas (instancias operativas, dañadas o de baja) guardadas.\n\n" +
                "Para poder eliminar este recurso del perfil, primero debes purgar o trasladar\n" +
                "todas las unidades físicas de este tipo fuera de este salón.", 
                "Operación Cancelada de Forma Segura", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 32));
        return btn;
    }
}