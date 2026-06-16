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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.DetalleInventario;
import com.stocke.model.Espacio;
import com.stocke.model.RecursoMaestro;
import com.stocke.service.EspacioService;

public class PanelInventarioActivos extends JPanel {

    private JComboBox<String> comboEspacios;
    private JTable tablaInventario;
    private DefaultTableModel modeloInventario;

    private final EspacioService espacioService;
    private Map<String, Integer> mapaEspacios = new HashMap<>();
    
    // 👇 NUEVO CANDADO DE TRADUCCIÓN: Relaciona nombres con IDs para cumplir con tu DetalleInventario 👇
    private Map<String, Integer> mapaTraductorRecursos = new HashMap<>();

    // Paleta Dark Mode Stock-e
    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    private final Color COLOR_BOTON_ACCION = new Color(13, 110, 253);

    public PanelInventarioActivos() {
        this.espacioService = new EspacioService();

        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        inicializarComponentes();
        cargarComboEspacios();
    }

    private void inicializarComponentes() {
        // --- 1. CABECERA: SELECCIÓN DE ESPACIO ---
        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Control de Unidades Físicas (Inventario Activo)");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO);
        panelNorte.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelFiltro = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        panelFiltro.setBackground(COLOR_FONDO);
        JLabel lblFiltro = new JLabel("Seleccionar Espacio Físico:");
        lblFiltro.setForeground(COLOR_TEXTO);
        lblFiltro.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        comboEspacios = new JComboBox<>();
        comboEspacios.setPreferredSize(new Dimension(300, 35));
        comboEspacios.setBackground(COLOR_INPUT_BG);
        comboEspacios.setForeground(COLOR_TEXTO);
        
        comboEspacios.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String nombreSeleccionado = (String) e.getItem();
                Integer idEspacio = mapaEspacios.get(nombreSeleccionado);
                if (idEspacio != null) {
                    cargarTablaInventario(idEspacio);
                }
            }
        });

        panelFiltro.add(lblFiltro);
        panelFiltro.add(comboEspacios);
        panelNorte.add(panelFiltro, BorderLayout.SOUTH);

        add(panelNorte, BorderLayout.NORTH);

        // --- 2. CENTRO: TABLA DE INVENTARIO ---
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBackground(COLOR_PANEL);
        panelCentral.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Mantenemos la columna "ID Maestro" oculta o visible en la UI para control interno de eventos
        modeloInventario = new DefaultTableModel(new String[]{
            "ID Maestro", "Nombre del Recurso", "Activos (OK)", "Inactivos (Dañados)", "Bajas (No Usables)", "Total Físico"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        tablaInventario = new JTable(modeloInventario);
        tablaInventario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInventario.setBackground(COLOR_PANEL);
        tablaInventario.setForeground(COLOR_TEXTO);
        tablaInventario.setRowHeight(30);
        tablaInventario.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                header.setBackground(new Color(40, 40, 40));
                header.setForeground(Color.WHITE);
                header.setFont(header.getFont().deriveFont(Font.BOLD));
                return header;
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaInventario);
        scrollTabla.getViewport().setBackground(COLOR_PANEL);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // --- 3. SUR: BOTONES DE ACCIÓN ---
        JPanel panelSur = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 0));
        panelSur.setBackground(COLOR_FONDO);
        panelSur.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnIngresarLote = crearBoton("➕ Ingresar Nuevo Lote", new Color(25, 135, 84));
        btnIngresarLote.addActionListener(e -> abrirDialogoIngresoLote());

        JButton btnRedefinirEstados = crearBoton("⚙️ Modificar Estados (Redefinir)", COLOR_BOTON_ACCION);
        btnRedefinirEstados.addActionListener(e -> abrirDialogoRedefinir());

        panelSur.add(btnRedefinirEstados);
        panelSur.add(btnIngresarLote);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void cargarComboEspacios() {
        comboEspacios.removeAllItems();
        mapaEspacios.clear();
        
        List<Espacio> espacios = espacioService.obtenerTodosPorPlantel();
        if (espacios == null || espacios.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ No hay espacios físicos registrados.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (Espacio e : espacios) {
            comboEspacios.addItem(e.getNombre());
            mapaEspacios.put(e.getNombre(), e.getIdEspacio());
        }
        if (comboEspacios.getItemCount() > 0) {
            comboEspacios.setSelectedIndex(0);
            String nombreSeleccionado = comboEspacios.getItemAt(0);
            Integer idEspacio = mapaEspacios.get(nombreSeleccionado);
            if (idEspacio != null) {
                cargarTablaInventario(idEspacio);
            }
        }
    }

    // 👇 AQUÍ SE RESUELVE LA DISCREPANCIA DE TU DETALLEINVENTARIO 👇
    private void cargarTablaInventario(int idEspacio) {
        modeloInventario.setRowCount(0);
        mapaTraductorRecursos.clear(); // Limpiamos caché del espacio anterior

        // 1. Mapeo estructural intermedio: Obtenemos qué recursos tiene permitidos el espacio y guardamos sus IDs reales
        List<RecursoMaestro> autorizados = espacioService.obtenerRecursosPermitidosUI(idEspacio);
        if (autorizados != null) {
            for (RecursoMaestro rm : autorizados) {
                mapaTraductorRecursos.put(rm.getNombre(), rm.getIdRecursoMaestro());
            }
        }

        // 2. Consumimos tu DTO puro tal cual lo tienes programado
        List<DetalleInventario> inventario = espacioService.obtenerInventarioFisicoUI(idEspacio);
        
        if (inventario != null) {
            for (DetalleInventario d : inventario) {
                // Recuperamos el ID relacional desde nuestro diccionario UI usando el nombre que provee tu DTO
                Integer idMaestroReal = mapaTraductorRecursos.get(d.nombreRecurso);
                if (idMaestroReal == null) {
                    idMaestroReal = 0; // Por seguridad relacional en caso de inconsistencia huérfana
                }

                int total = d.activos + d.inactivos + d.bajas;
                
                // Agregamos la fila. El ID Maestro se inyecta en la columna index 0 para que los botones operen perfectamente
                modeloInventario.addRow(new Object[]{
                    idMaestroReal, 
                    d.nombreRecurso,
                    d.activos,
                    d.inactivos,
                    d.bajas,
                    total
                });
            }
        }
    }

    private void abrirDialogoIngresoLote() {
        String espacioSeleccionado = (String) comboEspacios.getSelectedItem();
        if (espacioSeleccionado == null) return;
        int idEspacio = mapaEspacios.get(espacioSeleccionado);

        List<RecursoMaestro> permitidos = espacioService.obtenerRecursosPermitidosUI(idEspacio);
        if (permitidos == null || permitidos.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "⛔ Este espacio no tiene configurado ningún recurso permitido.", 
                "Operación Bloqueada", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialogo = crearDialogoBase("Ingresar Nuevo Lote Físico a: " + espacioSeleccionado, 450, 380);
        JPanel panel = (JPanel) dialogo.getContentPane();

        JComboBox<String> comboPermitidos = new JComboBox<>();
        Map<String, Integer> mapaPermitidosLocal = new HashMap<>();
        for (RecursoMaestro rm : permitidos) {
            comboPermitidos.addItem(rm.getNombre());
            mapaPermitidosLocal.put(rm.getNombre(), rm.getIdRecursoMaestro());
        }

        JTextField txtAct = crearInputNumerico();
        JTextField txtIna = crearInputNumerico();
        JTextField txtBug = crearInputNumerico();

        panel.add(crearFilaFormulario("Recurso a Ingresar:", comboPermitidos));
        panel.add(crearFilaFormulario("Cantidad Activos (OK):", txtAct));
        panel.add(crearFilaFormulario("Cantidad Inactivos (Dañados):", txtIna));
        panel.add(crearFilaFormulario("Cantidad Bajas (Purgables):", txtBug));

        JButton btnGuardar = crearBoton("Confirmar Ingreso a BD", new Color(25, 135, 84));
        btnGuardar.addActionListener(e -> {
            try {
                int act = parseCantidad(txtAct);
                int ina = parseCantidad(txtIna);
                int baj = parseCantidad(txtBug);

                if (act + ina + baj <= 0) {
                    JOptionPane.showMessageDialog(dialogo, "⛔ Debes ingresar al menos 1 unidad.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int idRecurso = mapaPermitidosLocal.get((String) comboPermitidos.getSelectedItem());
                
                boolean exito = espacioService.ingresarRecursosLote(idEspacio, idRecurso, act, ina, baj);
                if (exito) {
                    JOptionPane.showMessageDialog(dialogo, "✅ Lote registrado con éxito y guardado en Bitácora.");
                    dialogo.dispose();
                    cargarTablaInventario(idEspacio);
                } else {
                    JOptionPane.showMessageDialog(dialogo, "❌ Error al registrar lote.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "⛔ Solo se permiten números enteros.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(btnGuardar);
        dialogo.setVisible(true);
    }

    private void abrirDialogoRedefinir() {
        int fila = tablaInventario.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un recurso de la tabla para modificar sus estados.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Aquí leemos de la columna 0, la cual contiene el ID Maestro real que recuperamos con el diccionario inverso
        int idRecurso = (int) modeloInventario.getValueAt(fila, 0);
        String nombreRecurso = (String) modeloInventario.getValueAt(fila, 1);
        int totalActual = (int) modeloInventario.getValueAt(fila, 5); 
        int idEspacio = mapaEspacios.get((String) comboEspacios.getSelectedItem());

        JDialog dialogo = crearDialogoBase("Redefinir Estados: " + nombreRecurso, 400, 350);
        JPanel panel = (JPanel) dialogo.getContentPane();

        JLabel lblInfo = new JLabel("Total físico estricto: " + totalActual + " unidades.");
        lblInfo.setForeground(new Color(255, 193, 7)); 
        panel.add(lblInfo);

        JTextField txtAct = crearInputNumerico(); txtAct.setText(modeloInventario.getValueAt(fila, 2).toString());
        JTextField txtIna = crearInputNumerico(); txtIna.setText(modeloInventario.getValueAt(fila, 3).toString());
        JTextField txtBaj = crearInputNumerico(); txtBaj.setText(modeloInventario.getValueAt(fila, 4).toString());

        panel.add(crearFilaFormulario("Nuevos Activos:", txtAct));
        panel.add(crearFilaFormulario("Nuevos Inactivos:", txtIna));
        panel.add(crearFilaFormulario("Nuevas Bajas:", txtBaj));

        JButton btnGuardar = crearBoton("Aplicar Redefinición", COLOR_BOTON_ACCION);
        btnGuardar.addActionListener(e -> {
            try {
                int act = parseCantidad(txtAct);
                int ina = parseCantidad(txtIna);
                int baj = parseCantidad(txtBaj);

                // VALIDACIÓN MATEMÁTICA EN UI CONCORDANTE CON EL BACKEND
                if (act + ina + baj != totalActual) {
                    JOptionPane.showMessageDialog(dialogo, 
                        "⛔ ERROR MATEMÁTICO:\nLa suma de los nuevos estados (" + (act+ina+baj) + ") debe ser exactamente igual al inventario total existente (" + totalActual + ").", 
                        "Inconsistencia", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Ejecución segura pasándole el ID exacto que requería el Backend
                boolean exito = espacioService.redefinirEstadosInventario(idEspacio, idRecurso, act, ina, baj);
                if (exito) {
                    JOptionPane.showMessageDialog(dialogo, "✅ Estados actualizados correctamente.");
                    dialogo.dispose();
                    cargarTablaInventario(idEspacio);
                } else {
                    JOptionPane.showMessageDialog(dialogo, "❌ Error al modificar estados en BD.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "⛔ Formato inválido. Usa solo números.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(btnGuardar);
        dialogo.setVisible(true);
    }

    private int parseCantidad(JTextField txt) throws NumberFormatException {
        String texto = txt.getText().trim();
        if (texto.isEmpty()) return 0;
        return Integer.parseInt(texto);
    }

    private JDialog crearDialogoBase(String titulo, int ancho, int alto) {
        JDialog dialogo = new JDialog();
        dialogo.setTitle(titulo);
        dialogo.setSize(ancho, alto);
        dialogo.setLocationRelativeTo(this);
        dialogo.setModal(true);
        dialogo.setResizable(false);
        
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10)); 
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        dialogo.setContentPane(panel);
        return dialogo;
    }

    private JPanel crearFilaFormulario(String texto, Component input) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(COLOR_PANEL);
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COLOR_TEXTO);
        lbl.setPreferredSize(new Dimension(180, 30));
        panel.add(lbl, BorderLayout.WEST);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private JTextField crearInputNumerico() {
        JTextField txt = new JTextField("0");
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
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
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
        btn.setPreferredSize(new Dimension(220, 35));
        return btn;
    }
}