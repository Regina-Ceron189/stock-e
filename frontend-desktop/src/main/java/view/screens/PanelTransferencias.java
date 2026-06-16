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
import java.awt.event.ItemEvent;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.DetalleInventario;
import com.stocke.model.Espacio;
import com.stocke.model.RecursoMaestro;
import com.stocke.service.EspacioService;

public class PanelTransferencias extends JPanel {

    private JComboBox<String> comboOrigen;
    private JComboBox<String> comboDestino;
    private JTable tablaInventarioOrigen;
    private DefaultTableModel modeloTabla;
    
    private JTextField txtActivos;
    private JTextField txtInactivos;
    private JTextField txtBajas;

    private final EspacioService espacioService;
    private Map<String, Integer> mapaEspacios = new HashMap<>();
    private Map<String, Integer> mapaTraductorRecursos = new HashMap<>();

    // Paleta Dark Mode
    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    private final Color COLOR_BOTON_ACCION = new Color(13, 110, 253);

    public PanelTransferencias() {
        this.espacioService = new EspacioService();

        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        inicializarUI();
        cargarEspacios();
    }

    private void inicializarUI() {
        // --- 1. CABECERA: SELECCIÓN DE RUTAS ---
        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Módulo de Transferencia de Inventario");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO);
        panelNorte.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelRutas = new JPanel(new GridLayout(1, 2, 20, 0));
        panelRutas.setBackground(COLOR_FONDO);
        
        // Bloque Origen
        JPanel panelOrigen = new JPanel(new BorderLayout(5, 5));
        panelOrigen.setBackground(COLOR_FONDO);
        JLabel lblOrigen = new JLabel("🏠 Espacio de Origen (De dónde salen):");
        lblOrigen.setForeground(new Color(255, 193, 7)); // Amarillo para destacar
        comboOrigen = new JComboBox<>();
        estilizarCombo(comboOrigen);
        comboOrigen.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                actualizarTablaOrigen();
            }
        });
        panelOrigen.add(lblOrigen, BorderLayout.NORTH);
        panelOrigen.add(comboOrigen, BorderLayout.CENTER);

        // Bloque Destino
        JPanel panelDestino = new JPanel(new BorderLayout(5, 5));
        panelDestino.setBackground(COLOR_FONDO);
        JLabel lblDestino = new JLabel("🎯 Espacio de Destino (A dónde van):");
        lblDestino.setForeground(new Color(13, 110, 253)); 
        comboDestino = new JComboBox<>();
        estilizarCombo(comboDestino);
        panelDestino.add(lblDestino, BorderLayout.NORTH);
        panelDestino.add(comboDestino, BorderLayout.CENTER);

        panelRutas.add(panelOrigen);
        panelRutas.add(panelDestino);
        panelNorte.add(panelRutas, BorderLayout.SOUTH);
        
        add(panelNorte, BorderLayout.NORTH);

        // --- 2. CENTRO: TABLA DE INVENTARIO DISPONIBLE ---
        JPanel panelCentral = new JPanel(new BorderLayout(0, 10));
        panelCentral.setBackground(COLOR_PANEL);
        panelCentral.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTabla = new JLabel("Selecciona el recurso a transferir (Inventario del Origen):");
        lblTabla.setForeground(COLOR_TEXTO);
        panelCentral.add(lblTabla, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{
            "ID Maestro", "Nombre del Recurso", "Activos Disp.", "Inactivos Disp.", "Bajas Disp."
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        tablaInventarioOrigen = new JTable(modeloTabla);
        tablaInventarioOrigen.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInventarioOrigen.setBackground(COLOR_PANEL);
        tablaInventarioOrigen.setForeground(COLOR_TEXTO);
        tablaInventarioOrigen.setRowHeight(30);
        tablaInventarioOrigen.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                header.setBackground(new Color(40, 40, 40));
                header.setForeground(Color.WHITE);
                header.setFont(header.getFont().deriveFont(Font.BOLD));
                return header;
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaInventarioOrigen);
        scrollTabla.getViewport().setBackground(COLOR_PANEL);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        // --- 3. SUR: FORMULARIO DE CANTIDADES Y BOTÓN ---
        JPanel panelSur = new JPanel(new GridBagLayout());
        panelSur.setBackground(COLOR_PANEL);
        panelSur.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelSur.add(crearLabelBlanco("Cantidad Activos:"), gbc);
        txtActivos = crearInputNumerico();
        gbc.gridx = 1; gbc.gridy = 0;
        panelSur.add(txtActivos, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        panelSur.add(crearLabelBlanco("Cantidad Inactivos:"), gbc);
        txtInactivos = crearInputNumerico();
        gbc.gridx = 3; gbc.gridy = 0;
        panelSur.add(txtInactivos, gbc);

        gbc.gridx = 4; gbc.gridy = 0;
        panelSur.add(crearLabelBlanco("Cantidad Bajas:"), gbc);
        txtBajas = crearInputNumerico();
        gbc.gridx = 5; gbc.gridy = 0;
        panelSur.add(txtBajas, gbc);

        JButton btnTransferir = crearBoton("Ejecutar Transferencia 🚀", COLOR_BOTON_ACCION);
        btnTransferir.addActionListener(e -> procesarTransferencia());
        gbc.gridx = 6; gbc.gridy = 0;
        panelSur.add(btnTransferir, gbc);

        add(panelSur, BorderLayout.SOUTH);
    }

    // --- MÉTODOS DE NEGOCIO ---

    // 1. REEMPLAZA ESTE MÉTODO
    private void cargarEspacios() {
        comboOrigen.removeAllItems();
        comboDestino.removeAllItems();
        mapaEspacios.clear();
        
        List<Espacio> espacios = espacioService.obtenerTodosPorPlantel();
        if (espacios == null || espacios.isEmpty()) return;

        // CORRECCIÓN: PRIMERO guardamos ABSOLUTAMENTE TODOS los datos en el mapa
        for (Espacio e : espacios) {
            mapaEspacios.put(e.getNombre(), e.getIdEspacio());
        }
        
        // CORRECCIÓN: DESPUÉS agregamos los nombres a los combos. 
        // Así, cuando el evento salte automáticamente, el mapa ya tendrá el ID guardado.
        for (Espacio e : espacios) {
            comboOrigen.addItem(e.getNombre());
            comboDestino.addItem(e.getNombre());
        }
        
        // Forzar la primera carga si hay elementos
        if (comboOrigen.getItemCount() > 0) {
            actualizarTablaOrigen();
        }
    }

    // 2. REEMPLAZA ESTE MÉTODO
    private void actualizarTablaOrigen() {
        modeloTabla.setRowCount(0);
        mapaTraductorRecursos.clear();
        
        String nombreOrigen = (String) comboOrigen.getSelectedItem();
        if (nombreOrigen == null) return;
        
        // CORRECCIÓN: Usar 'Integer' (con mayúscula) nos permite verificar si es null 
        // antes de hacer operaciones, evitando que la aplicación entera colapse.
        Integer idOrigen = mapaEspacios.get(nombreOrigen);
        if (idOrigen == null) return; // Si por alguna razón no lo encuentra, aborta sin romper el programa.

        List<RecursoMaestro> autorizados = espacioService.obtenerRecursosPermitidosUI(idOrigen);
        if (autorizados != null) {
            for (RecursoMaestro rm : autorizados) {
                mapaTraductorRecursos.put(rm.getNombre(), rm.getIdRecursoMaestro());
            }
        }

        List<DetalleInventario> inventario = espacioService.obtenerInventarioFisicoUI(idOrigen);
        if (inventario != null) {
            for (DetalleInventario d : inventario) {
                Integer idMaestroReal = mapaTraductorRecursos.get(d.nombreRecurso);
                if (idMaestroReal == null) idMaestroReal = 0; 

                if ((d.activos + d.inactivos + d.bajas) > 0) {
                    modeloTabla.addRow(new Object[]{
                        idMaestroReal, d.nombreRecurso, d.activos, d.inactivos, d.bajas
                    });
                }
            }
        }
    }
    private void procesarTransferencia() {
        int fila = tablaInventarioOrigen.getSelectedRow();
        
        // 1. Validar Selección
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Selecciona un recurso de la tabla del Espacio Origen.", "Faltan Datos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nombreOrigen = (String) comboOrigen.getSelectedItem();
        String nombreDestino = (String) comboDestino.getSelectedItem();

        // 2. Validar que no sea el mismo salón
        if (nombreOrigen.equals(nombreDestino)) {
            JOptionPane.showMessageDialog(this, "⛔ Error Lógico: El espacio de origen y destino no pueden ser el mismo.", "Ruta Inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idOrigen = mapaEspacios.get(nombreOrigen);
        int idDestino = mapaEspacios.get(nombreDestino);
        int idRecurso = (int) modeloTabla.getValueAt(fila, 0);
        String nombreRecurso = (String) modeloTabla.getValueAt(fila, 1);

        try {
            int cantAct = parseCantidad(txtActivos);
            int cantIna = parseCantidad(txtInactivos);
            int cantBaj = parseCantidad(txtBajas);

            int totalMover = cantAct + cantIna + cantBaj;
            if (totalMover <= 0) {
                JOptionPane.showMessageDialog(this, "⛔ Ingresa al menos 1 unidad para transferir.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Validar contra el inventario disponible en la tabla
            int maxAct = (int) modeloTabla.getValueAt(fila, 2);
            int maxIna = (int) modeloTabla.getValueAt(fila, 3);
            int maxBaj = (int) modeloTabla.getValueAt(fila, 4);

            if (cantAct > maxAct || cantIna > maxIna || cantBaj > maxBaj) {
                JOptionPane.showMessageDialog(this, 
                    "⛔ Error de Existencias:\nEstás intentando transferir más unidades de las que posee el espacio origen.\nRevisa las columnas de disponibilidad.", 
                    "Falta de Inventario", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Ejecución del Servicio (Este servicio valida internamente si el destino lo tiene permitido)
            boolean exito = espacioService.transferirInventario(idOrigen, idDestino, idRecurso, cantAct, cantIna, cantBaj);
            
            if (exito) {
                JOptionPane.showMessageDialog(this, 
                    "✅ Transferencia Exitosa:\nSe movieron " + totalMover + " unidades de '" + nombreRecurso + "' a " + nombreDestino + ".", 
                    "Movimiento Completado", JOptionPane.INFORMATION_MESSAGE);
                
                // Limpiar campos y refrescar
                txtActivos.setText("0"); txtInactivos.setText("0"); txtBajas.setText("0");
                actualizarTablaOrigen();
            } else {
                // Si el backend devuelve false, es por su propio candado de permisos
                JOptionPane.showMessageDialog(this, 
                    "❌ La transferencia fue bloqueada por el Servidor.\n\n" +
                    "Posible causa: El Espacio Destino ('" + nombreDestino + "') NO tiene autorizado el recurso '" + nombreRecurso + "'.\n" +
                    "Debe configurar el perfil del espacio en el módulo de 'Gestión de Espacios'.", 
                    "Regla de Negocio Incumplida", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "⛔ Solo se permiten números enteros en las cantidades.", "Formato Inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MÉTODOS VISUALES AUXILIARES ---

    private int parseCantidad(JTextField txt) throws NumberFormatException {
        String texto = txt.getText().trim();
        if (texto.isEmpty()) return 0;
        return Integer.parseInt(texto);
    }

    private void estilizarCombo(JComboBox<String> combo) {
        combo.setPreferredSize(new Dimension(300, 35));
        combo.setBackground(COLOR_INPUT_BG);
        combo.setForeground(COLOR_TEXTO);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private JLabel crearLabelBlanco(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    private JTextField crearInputNumerico() {
        JTextField txt = new JTextField("0");
        txt.setPreferredSize(new Dimension(60, 30));
        txt.setBackground(COLOR_INPUT_BG);
        txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(Color.WHITE);
        txt.setHorizontalAlignment(JTextField.CENTER);
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE), 
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(240, 40));
        return btn;
    }
}