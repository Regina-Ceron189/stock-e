// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.Bitacora;
import com.stocke.model.Espacio;
import com.stocke.model.RecursoMaestro;
import com.stocke.model.Sesion;
import com.stocke.service.BitacoraService;
import com.stocke.service.CatalogoRecursoService;
import com.stocke.service.EspacioService;

public class PanelAuditoriaYBajas extends JPanel {

    private final BitacoraService bitacoraService = new BitacoraService();
    private final EspacioService espacioService = new EspacioService();
    private final CatalogoRecursoService recursoService = new CatalogoRecursoService();

    private JTabbedPane panelPestanas;
    
    // Componentes: Bitácora
    private JTable tablaBitacora;
    private DefaultTableModel modeloBitacora;
    private JComboBox<String> comboFiltroRol;
    private JButton btnFiltrarBitacora;

    // Componentes: Bajas Definitivas (Formulario)
    private JTextField txtIdEspacio;
    private JTextField txtIdRecursoMaestro;
    private JButton btnConsultarBajas;
    private JLabel lblUnidadesDisponibles;
    private JSpinner spinnerCantidadPurgar;
    private JButton btnEjecutarPurga;
    
    // Componentes: Bajas Definitivas (Directorios dinámicos)
    private JTable tablaRefEspacios;
    private JTable tablaRefRecursos;
    private DefaultTableModel modeloRefEspacios;
    private DefaultTableModel modeloRefRecursos;
    private JScrollPane scrollRecursos; // Declarado aquí para poder actualizar su título
    private JButton btnCargarDirectorios;

    // Paleta de Colores
    private final Color COLOR_FONDO = new Color(18, 18, 24);
    private final Color COLOR_PANEL_INTERNO = new Color(28, 28, 36);
    private final Color COLOR_TEXTO = new Color(240, 240, 245);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(50, 50, 65);
    private final Color COLOR_AZUL_VIVO = new Color(30, 144, 255); 
    private final Color COLOR_ROJO_PELIGRO = new Color(220, 53, 69);

    public PanelAuditoriaYBajas() {
        setLayout(new BorderLayout());
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0)); 
        UIManager.put("TabbedPane.background", COLOR_PANEL_INTERNO);
        UIManager.put("TabbedPane.foreground", COLOR_TEXTO);
        UIManager.put("TabbedPane.selected", COLOR_AZUL_VIVO);
        UIManager.put("TabbedPane.contentAreaColor", COLOR_FONDO);
        UIManager.put("TabbedPane.borderHighlightColor", COLOR_BORDE);

        panelPestanas = new JTabbedPane(JTabbedPane.TOP);
        panelPestanas.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panelPestanas.addTab("🛡️ Bitácora de Auditoría", construirPanelBitacora());
        panelPestanas.addTab("🗑️ Purga de Bajas Administrativas", construirPanelBajas());

        add(panelPestanas, BorderLayout.CENTER);
        configurarEventos();
    }

    private JPanel construirPanelBitacora() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_FONDO);

        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        barraFiltros.setBackground(COLOR_PANEL_INTERNO);
        barraFiltros.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));

        JLabel lblFiltro = new JLabel("Filtrar historial por Rol:");
        lblFiltro.setForeground(COLOR_TEXTO);
        lblFiltro.setFont(new Font("Segoe UI", Font.BOLD, 13));

        comboFiltroRol = new JComboBox<>(new String[]{"1 - Administrador del Sistema", "2 - Administrador Escolar"});
        comboFiltroRol.setBackground(COLOR_INPUT_BG);
        comboFiltroRol.setForeground(COLOR_TEXTO);
        comboFiltroRol.setOpaque(true);
        comboFiltroRol.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboFiltroRol.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                java.awt.Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBackground(isSelected ? COLOR_AZUL_VIVO : COLOR_INPUT_BG);
                c.setForeground(COLOR_TEXTO);
                return c;
            }
        });

        btnFiltrarBitacora = crearBoton("Cargar Historial", COLOR_AZUL_VIVO);

        barraFiltros.add(lblFiltro);
        barraFiltros.add(comboFiltroRol);
        barraFiltros.add(btnFiltrarBitacora);

        String[] columnas = {"Fecha y Hora", "ID Usuario", "Acción Realizada", "Afectaciones"};
        modeloBitacora = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaBitacora = new JTable(modeloBitacora);
        estilizarTabla(tablaBitacora);

        JScrollPane scrollPane = new JScrollPane(tablaBitacora);
        scrollPane.getViewport().setBackground(COLOR_PANEL_INTERNO);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));

        panel.add(barraFiltros, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel construirPanelBajas() {
        JPanel panelPadre = new JPanel(new BorderLayout(10, 10));
        panelPadre.setBackground(COLOR_FONDO);

        // --- 1. SECCIÓN SUPERIOR: DIRECTORIOS DE REFERENCIA ---
        JPanel panelDirectorios = new JPanel(new GridLayout(1, 2, 10, 0));
        panelDirectorios.setBackground(COLOR_FONDO);

        // Tabla Espacios
        modeloRefEspacios = new DefaultTableModel(new String[]{"ID Espacio", "Nombre del Espacio"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaRefEspacios = new JTable(modeloRefEspacios);
        estilizarTabla(tablaRefEspacios);
        JScrollPane scrollEspacios = new JScrollPane(tablaRefEspacios);
        scrollEspacios.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_BORDE), "1. Selecciona un Espacio", 0, 0, new Font("Segoe UI", Font.BOLD, 12), COLOR_TEXTO));
        scrollEspacios.getViewport().setBackground(COLOR_PANEL_INTERNO);

        // Tabla Recursos Maestros (Dinámica)
        modeloRefRecursos = new DefaultTableModel(new String[]{"ID Recurso", "Nombre del Recurso"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaRefRecursos = new JTable(modeloRefRecursos);
        estilizarTabla(tablaRefRecursos);
        scrollRecursos = new JScrollPane(tablaRefRecursos);
        scrollRecursos.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_BORDE), "2. Recursos Asignados al Espacio", 0, 0, new Font("Segoe UI", Font.BOLD, 12), COLOR_TEXTO));
        scrollRecursos.getViewport().setBackground(COLOR_PANEL_INTERNO);

        panelDirectorios.add(scrollEspacios);
        panelDirectorios.add(scrollRecursos);

        JPanel panelHeaderDiccionario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelHeaderDiccionario.setBackground(COLOR_FONDO);
        btnCargarDirectorios = crearBoton("Cargar Espacios del Plantel", COLOR_AZUL_VIVO);
        panelHeaderDiccionario.add(btnCargarDirectorios);

        JPanel panelArriba = new JPanel(new BorderLayout());
        panelArriba.setBackground(COLOR_FONDO);
        panelArriba.add(panelHeaderDiccionario, BorderLayout.NORTH);
        panelArriba.add(panelDirectorios, BorderLayout.CENTER);
        panelArriba.setPreferredSize(new Dimension(0, 200));

        // --- 2. SECCIÓN INFERIOR: FORMULARIO DE ACCIÓN ---
        JPanel panelAccionesAbajo = new JPanel(new GridBagLayout());
        panelAccionesAbajo.setBackground(COLOR_FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(COLOR_PANEL_INTERNO);
        panelForm.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_BORDE), "3. Validar Inoperables", 0, 0, new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXTO));
        
        GridBagConstraints gbcForm = new GridBagConstraints();
        gbcForm.insets = new Insets(8, 8, 8, 8);
        gbcForm.fill = GridBagConstraints.HORIZONTAL;

        // Se inicializan sin bloqueo (Editables)
        txtIdEspacio = crearTextField();
        txtIdRecursoMaestro = crearTextField();
        btnConsultarBajas = crearBoton("Verificar Disponibilidad", COLOR_AZUL_VIVO);

        JLabel lblE = new JLabel("ID del Espacio:"); lblE.setForeground(COLOR_TEXTO);
        JLabel lblR = new JLabel("ID del Recurso:"); lblR.setForeground(COLOR_TEXTO);

        gbcForm.gridx = 0; gbcForm.gridy = 0; panelForm.add(lblE, gbcForm);
        gbcForm.gridx = 1; panelForm.add(txtIdEspacio, gbcForm);
        gbcForm.gridx = 0; gbcForm.gridy = 1; panelForm.add(lblR, gbcForm);
        gbcForm.gridx = 1; panelForm.add(txtIdRecursoMaestro, gbcForm);
        gbcForm.gridx = 0; gbcForm.gridy = 2; gbcForm.gridwidth = 2; panelForm.add(btnConsultarBajas, gbcForm);

        JPanel panelAccion = new JPanel(new GridBagLayout());
        panelAccion.setBackground(COLOR_PANEL_INTERNO);
        panelAccion.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_BORDE), "4. Ejecución de Purga Permanente", 0, 0, new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXTO));
        
        GridBagConstraints gbcAccion = new GridBagConstraints();
        gbcAccion.insets = new Insets(8, 8, 8, 8);
        gbcAccion.fill = GridBagConstraints.HORIZONTAL;

        lblUnidadesDisponibles = new JLabel("Unidades en Baja Administrativa: 0");
        lblUnidadesDisponibles.setForeground(COLOR_TEXTO);
        lblUnidadesDisponibles.setFont(new Font("Segoe UI", Font.BOLD, 13));

        spinnerCantidadPurgar = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        spinnerCantidadPurgar.setBackground(COLOR_FONDO);
        spinnerCantidadPurgar.getEditor().getComponent(0).setBackground(COLOR_PANEL_INTERNO);
        spinnerCantidadPurgar.getEditor().getComponent(0).setForeground(COLOR_TEXTO);

        btnEjecutarPurga = crearBoton("Eliminar Permanentemente de MySQL", COLOR_ROJO_PELIGRO);
        btnEjecutarPurga.setEnabled(false);

        JLabel lblC = new JLabel("Cantidad a destruir:"); lblC.setForeground(COLOR_TEXTO);

        gbcAccion.gridx = 0; gbcAccion.gridy = 0; panelAccion.add(lblUnidadesDisponibles, gbcAccion);
        gbcAccion.gridy = 1; panelAccion.add(lblC, gbcAccion);
        gbcAccion.gridy = 2; panelAccion.add(spinnerCantidadPurgar, gbcAccion);
        gbcAccion.gridy = 3; panelAccion.add(btnEjecutarPurga, gbcAccion);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5; panelAccionesAbajo.add(panelForm, gbc);
        gbc.gridx = 1; panelAccionesAbajo.add(panelAccion, gbc);

        panelPadre.add(panelArriba, BorderLayout.NORTH);
        panelPadre.add(panelAccionesAbajo, BorderLayout.CENTER);

        // Cargar Espacios Iniciales
        cargarEspacios();

        return panelPadre;
    }

    private void cargarEspacios() {
        btnCargarDirectorios.setEnabled(false);
        new Thread(() -> {
            try {
                List<Espacio> espacios = espacioService.obtenerTodosPorPlantel();
                
                SwingUtilities.invokeLater(() -> {
                    modeloRefEspacios.setRowCount(0);
                    modeloRefRecursos.setRowCount(0); // Limpiar recursos al refrescar espacios
                    
                    if(espacios != null) {
                        for (Espacio e : espacios) {
                            modeloRefEspacios.addRow(new Object[]{e.getIdEspacio(), e.getNombre()});
                        }
                    }
                    btnCargarDirectorios.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> btnCargarDirectorios.setEnabled(true));
            }
        }).start();
    }
    
    // MÉTODO NUEVO: Carga recursos según el espacio seleccionado
    private void cargarRecursosAsignados(int idEspacio, String nombreEspacio) {
        new Thread(() -> {
            try {
                // Utiliza el método nuevo que agregamos a EspacioService
                List<RecursoMaestro> recursosAsignados = espacioService.obtenerRecursosPermitidosUI(idEspacio);
                
                SwingUtilities.invokeLater(() -> {
                    modeloRefRecursos.setRowCount(0);
                    scrollRecursos.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_BORDE), "2. Recursos en: " + nombreEspacio, 0, 0, new Font("Segoe UI", Font.BOLD, 12), COLOR_TEXTO));
                    
                    if(recursosAsignados != null && !recursosAsignados.isEmpty()) {
                        for (RecursoMaestro rm : recursosAsignados) {
                            modeloRefRecursos.addRow(new Object[]{rm.getIdRecursoMaestro(), rm.getNombre()});
                        }
                    } else {
                        modeloRefRecursos.addRow(new Object[]{"-", "Sin recursos asignados"});
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al cargar recursos: " + ex.getMessage()));
            }
        }).start();
    }

    private void configurarEventos() {
        btnCargarDirectorios.addActionListener(e -> cargarEspacios());

        // Evento Inteligente: Al hacer clic en un Espacio, se llena el form y se actualiza la tabla 2
        tablaRefEspacios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaRefEspacios.getSelectedRow();
                if (fila != -1) {
                    int idEspacio = (int) modeloRefEspacios.getValueAt(fila, 0);
                    String nombreEspacio = modeloRefEspacios.getValueAt(fila, 1).toString();
                    
                    txtIdEspacio.setText(String.valueOf(idEspacio));
                    txtIdRecursoMaestro.setText(""); // Limpiamos el recurso anterior
                    
                    // Disparamos la actualización dinámica
                    cargarRecursosAsignados(idEspacio, nombreEspacio);
                }
            }
        });

        // Auto-llenado al dar clic en Tabla de Recursos
        tablaRefRecursos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaRefRecursos.getSelectedRow();
                if (fila != -1) {
                    String valorId = modeloRefRecursos.getValueAt(fila, 0).toString();
                    if (!valorId.equals("-")) {
                        txtIdRecursoMaestro.setText(valorId);
                    }
                }
            }
        });

        // Cargar Historial de Bitácora
        btnFiltrarBitacora.addActionListener(e -> {
            int rolSeleccionado = comboFiltroRol.getSelectedIndex() + 1;
            btnFiltrarBitacora.setEnabled(false);

            new Thread(() -> {
                try {
                    List<Bitacora> historial = bitacoraService.obtenerHistorialPorRolParaUI(rolSeleccionado);
                    
                    SwingUtilities.invokeLater(() -> {
                        modeloBitacora.setRowCount(0);
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        
                        if(historial != null) {
                            for (Bitacora b : historial) {
                                String afectados = "";
                                if (b.getIdEspacio() != null) afectados += "Espacio: " + b.getIdEspacio() + " ";
                                if (b.getIdInstancia() != null) afectados += "Instancia: " + b.getIdInstancia();
                                if (afectados.isEmpty()) afectados = "Global";

                                modeloBitacora.addRow(new Object[]{
                                    b.getFechaHora() != null ? sdf.format(b.getFechaHora()) : "N/A",
                                    b.getIdUsuario(),
                                    b.getDescripcionAccion(),
                                    afectados
                                });
                            }
                        }
                        btnFiltrarBitacora.setEnabled(true);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Error de lectura: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        btnFiltrarBitacora.setEnabled(true);
                    });
                }
            }).start();
        });

        // Consultar Disponibilidad
        btnConsultarBajas.addActionListener(e -> {
            String strEspacio = txtIdEspacio.getText().trim();
            String strRecurso = txtIdRecursoMaestro.getText().trim();

            if (strEspacio.isEmpty() || strRecurso.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Debes ingresar un Espacio y un Recurso válidos.", "Campos Vacíos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int idEspacio = Integer.parseInt(strEspacio);
                int idRecurso = Integer.parseInt(strRecurso);

                new Thread(() -> {
                    try {
                        int cantidad = espacioService.obtenerCantidadEnBaja(idEspacio, idRecurso);
                        SwingUtilities.invokeLater(() -> {
                            lblUnidadesDisponibles.setText("Unidades en Baja Administrativa: " + cantidad);
                            if (cantidad > 0) {
                                spinnerCantidadPurgar.setModel(new SpinnerNumberModel(1, 1, cantidad, 1));
                                btnEjecutarPurga.setEnabled(true);
                            } else {
                                spinnerCantidadPurgar.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                                btnEjecutarPurga.setEnabled(false);
                                JOptionPane.showMessageDialog(this, "ℹ️ Este recurso no tiene unidades inoperables registradas en este espacio.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                            }
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Error al consultar.", "Error", JOptionPane.ERROR_MESSAGE));
                    }
                }).start();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❌ Los IDs deben ser valores numéricos enteros.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Ejecutar Purga (AHORA CON MENSAJE EXPLICITO SI FALLA SEGURIDAD)
        btnEjecutarPurga.addActionListener(e -> {
            if (!Sesion.estaLogueado() || Sesion.getUsuario().getIdRol() != 1) {
                JOptionPane.showMessageDialog(this, "⛔ ACCESO DENEGADO: Solo el Administrador del Sistema puede ejecutar la purga de la base de datos.", "Restricción de Rol", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int idEspacio = Integer.parseInt(txtIdEspacio.getText().trim());
            int idRecurso = Integer.parseInt(txtIdRecursoMaestro.getText().trim());
            int cantidadAPurgar = (Integer) spinnerCantidadPurgar.getValue();

            int confirmacion = JOptionPane.showConfirmDialog(this, 
                "⚠️ ¿Confirmas la eliminación permanente de " + cantidadAPurgar + " unidades?\nEsta acción es totalmente irreversible en MySQL.",
                "CONFIRMACIÓN CRÍTICA", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirmacion == JOptionPane.YES_OPTION) {
                btnEjecutarPurga.setEnabled(false);
                new Thread(() -> {
                    boolean exito = espacioService.purgarBajasAdministrativas(idEspacio, idRecurso, cantidadAPurgar);
                    SwingUtilities.invokeLater(() -> {
                        if (exito) {
                            JOptionPane.showMessageDialog(this, "✅ Recursos purgados con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                            txtIdEspacio.setText("");
                            txtIdRecursoMaestro.setText("");
                            lblUnidadesDisponibles.setText("Unidades en Baja Administrativa: 0");
                            spinnerCantidadPurgar.setModel(new SpinnerNumberModel(0, 0, 0, 1));
                            btnEjecutarPurga.setEnabled(false);
                        } else {
                            JOptionPane.showMessageDialog(this, "❌ Error al intentar purgar los datos.", "Error de BD", JOptionPane.ERROR_MESSAGE);
                            btnEjecutarPurga.setEnabled(true);
                        }
                    });
                }).start();
            }
        });
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(28);
        tabla.setBackground(COLOR_PANEL_INTERNO);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setSelectionBackground(new Color(30, 144, 255, 80));
        tabla.setSelectionForeground(Color.WHITE);

        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel header = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                header.setBackground(new Color(40, 40, 50));
                header.setForeground(Color.WHITE);
                header.setFont(new Font("Segoe UI", Font.BOLD, 13));
                header.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
                header.setHorizontalAlignment(JLabel.CENTER);
                return header;
            }
        });
    }

    private JTextField crearTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(COLOR_FONDO);
        tf.setForeground(COLOR_TEXTO);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDE, 1),
            BorderFactory.createEmptyBorder(5, 7, 5, 7)
        ));
        tf.setEditable(true); // <--- AHORA SÍ ES EDITABLE MANUALMENTE
        return tf;
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? fondo : COLOR_BORDE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}