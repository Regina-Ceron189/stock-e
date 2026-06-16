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
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.stocke.model.Sesion;
import com.stocke.model.Usuario;
import com.stocke.service.UsuarioService;

public class PanelGestionUsuarios extends JPanel {
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JTextField txtNombre, txtCorreo;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRol;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnExportar, btnLimpiar;
    
    private UsuarioService usuarioService;
    private int idUsuarioSeleccionado = -1;

    // --- PALETA DARK MODE PROFESIONAL ---
    private final Color COLOR_FONDO = new Color(18, 18, 18);
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_INPUT_BG = new Color(45, 45, 45);
    private final Color COLOR_BORDE = new Color(60, 60, 60);
    
    private final Color COLOR_BOTON_ACCION = new Color(13, 110, 253);
    private final Color COLOR_BOTON_PELIGRO = new Color(220, 53, 69);
    private final Color COLOR_BOTON_SECUNDARIO = new Color(108, 117, 125);

    public PanelGestionUsuarios() {
        this.usuarioService = new UsuarioService();
        setLayout(new BorderLayout(20, 20));
        setBackground(COLOR_FONDO);
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- 1. PANEL IZQUIERDO: LA TABLA MAESTRA ---
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(COLOR_PANEL);
        panelTabla.setOpaque(true);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTituloTabla = new JLabel("Directorio de Cuentas del Sistema");
        lblTituloTabla.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloTabla.setForeground(COLOR_TEXTO);
        lblTituloTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        panelTabla.add(lblTituloTabla, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre", "Correo", "Rol"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaUsuarios.setRowHeight(30);
        tablaUsuarios.setBackground(COLOR_PANEL);
        tablaUsuarios.setForeground(COLOR_TEXTO);
        tablaUsuarios.setGridColor(COLOR_BORDE);
        tablaUsuarios.setSelectionBackground(new Color(13, 110, 253, 100)); 
        tablaUsuarios.setSelectionForeground(Color.WHITE);
        tablaUsuarios.setFillsViewportHeight(true); 
        tablaUsuarios.setOpaque(true);
        
        tablaUsuarios.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
        
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaUsuarios.getSelectedRow() != -1) {
                cargarDatosEnFormulario();
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaUsuarios);
        scrollTabla.getViewport().setBackground(COLOR_PANEL);
        scrollTabla.getViewport().setOpaque(true);
        scrollTabla.setBackground(COLOR_PANEL);
        scrollTabla.setOpaque(true);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        JPanel corner = new JPanel();
        corner.setBackground(new Color(40, 40, 40));
        scrollTabla.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        // --- 2. PANEL DERECHO: FORMULARIO DE CONTROL ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(COLOR_PANEL);
        panelFormulario.setOpaque(true);
        panelFormulario.setPreferredSize(new Dimension(380, 0));
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 15, 0);
        gbc.gridx = 0; gbc.weightx = 1.0;

        JLabel lblTituloForm = new JLabel("Detalles del Usuario");
        lblTituloForm.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTituloForm.setForeground(COLOR_TEXTO);
        gbc.gridy = 0; panelFormulario.add(lblTituloForm, gbc);

        Font fontInput = new Font("Segoe UI", Font.PLAIN, 14);
        
        JLabel lblNombre = new JLabel("Nombre Completo:"); lblNombre.setForeground(COLOR_TEXTO);
        gbc.gridy = 1; gbc.insets = new Insets(10, 0, 5, 0); panelFormulario.add(lblNombre, gbc);
        txtNombre = crearInputOscuro(fontInput);
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 15, 0); panelFormulario.add(txtNombre, gbc);

        JLabel lblCorreo = new JLabel("Correo Electrónico:"); lblCorreo.setForeground(COLOR_TEXTO);
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 5, 0); panelFormulario.add(lblCorreo, gbc);
        txtCorreo = crearInputOscuro(fontInput);
        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 15, 0); panelFormulario.add(txtCorreo, gbc);

        JLabel lblPass = new JLabel("Contraseña (Min 8, 1 Mayus, 1 Num):"); lblPass.setForeground(COLOR_TEXTO);
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 5, 0); panelFormulario.add(lblPass, gbc);
        
        txtPassword = new JPasswordField();
        txtPassword.setFont(fontInput); 
        txtPassword.setBackground(COLOR_INPUT_BG);
        txtPassword.setForeground(COLOR_TEXTO); 
        txtPassword.setCaretColor(Color.WHITE);
        txtPassword.setOpaque(true);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(COLOR_BORDE), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 15, 0); panelFormulario.add(txtPassword, gbc);

        JLabel lblRol = new JLabel("Rol del Sistema:"); lblRol.setForeground(COLOR_TEXTO);
        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 5, 0); panelFormulario.add(lblRol, gbc);
        
        cmbRol = new JComboBox<>(new String[]{"SISTEMA (Admin Total)", "ESCOLAR (Gestor)"});
        cmbRol.setFont(fontInput); 
        cmbRol.setBackground(COLOR_INPUT_BG); 
        cmbRol.setForeground(COLOR_TEXTO);
        cmbRol.setOpaque(true);
        cmbRol.setUI(new BasicComboBoxUI());
        cmbRol.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        cmbRol.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (isSelected) {
                    c.setBackground(new Color(0, 102, 255)); // Azul vivo cuando pasas el mouse o seleccionas
                    c.setForeground(COLOR_TEXTO);
                } else {
                    c.setBackground(new Color(45, 45, 45));  // Fondo oscuro para los elementos en reposo
                    c.setForeground(COLOR_TEXTO);           // Texto blanco para que resalte
                }
                return c;
            }
        });
        gbc.gridy = 8; gbc.insets = new Insets(0, 0, 25, 0); panelFormulario.add(cmbRol, gbc);

        // --- BOTONES DE ACCIÓN CRUD ---
        JPanel panelBotones = new JPanel(new GridLayout(3, 2, 10, 10));
        panelBotones.setBackground(COLOR_PANEL);
        panelBotones.setOpaque(true); 
        
        btnGuardar = crearBoton("Registrar", COLOR_BOTON_ACCION);
        btnActualizar = crearBoton("Modificar", COLOR_BOTON_ACCION);
        btnEliminar = crearBoton("Dar de Baja", COLOR_BOTON_PELIGRO);
        btnExportar = crearBoton("PDF Credenciales", COLOR_BOTON_SECUNDARIO);
        btnLimpiar = crearBoton("Limpiar Form", COLOR_BOTON_SECUNDARIO);

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnExportar);
        panelBotones.add(btnLimpiar);

        gbc.gridy = 9; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.SOUTH;
        panelFormulario.add(panelBotones, gbc);

        add(panelTabla, BorderLayout.CENTER);
        add(panelFormulario, BorderLayout.EAST);

        asignarEventos();
        refrescarTabla();
    }

    private JTextField crearInputOscuro(Font font) {
        JTextField txt = new JTextField();
        txt.setFont(font);
        txt.setBackground(COLOR_INPUT_BG);
        txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(Color.WHITE);
        txt.setOpaque(true); 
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false); 
        btn.setBorderPainted(false);
        btn.setOpaque(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void asignarEventos() {
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        
        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();
            int idRol = cmbRol.getSelectedIndex() == 0 ? 1 : 2;

            if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Todos los campos son obligatorios.\nPor favor, completa el formulario antes de registrar.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
                JOptionPane.showMessageDialog(this, "❌ El nombre no es válido.\nSolo se permiten letras y espacios.", "Formato Incorrecto", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!correo.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                JOptionPane.showMessageDialog(this, "❌ El correo electrónico no tiene un formato válido.\nEjemplo: usuario@dominio.com", "Formato Incorrecto", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,12}$")) {
                JOptionPane.showMessageDialog(this, "❌ Contraseña inválida.\nDebe tener entre 8 y 12 caracteres, e incluir al menos:\n- Una letra mayúscula\n- Una letra minúscula\n- Un número", "Seguridad Débil", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (usuarioService.registrarNuevoUsuario(nombre, correo, password, idRol)) {
                JOptionPane.showMessageDialog(this, "✅ Usuario registrado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                refrescarTabla(); limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "❌ No se pudo registrar.\nEl correo electrónico ya se encuentra registrado por otro usuario o hubo un error interno.", "Error de Registro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnActualizar.addActionListener(e -> {
            if (idUsuarioSeleccionado == -1) {
                JOptionPane.showMessageDialog(this, "⚠️ Selecciona un usuario de la tabla primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (Sesion.estaLogueado() && idUsuarioSeleccionado == Sesion.getUsuario().getIdUsuario()) {
                JOptionPane.showMessageDialog(this, "⛔ No puedes modificar tu propia cuenta mientras estás conectado como este usuario.", "Acción Denegada", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String nombre = txtNombre.getText().trim();
            String correo = txtCorreo.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();
            int idRol = cmbRol.getSelectedIndex() == 0 ? 1 : 2;

            if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Todos los campos son obligatorios para modificar.\nSi no deseas cambiar la contraseña, vuelve a ingresarla.", "Campos Incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
                JOptionPane.showMessageDialog(this, "❌ El nombre no es válido.\nSolo se permiten letras y espacios.", "Formato Incorrecto", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!correo.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                JOptionPane.showMessageDialog(this, "❌ El correo electrónico no tiene un formato válido.", "Formato Incorrecto", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,12}$")) {
                JOptionPane.showMessageDialog(this, "❌ Contraseña inválida.\nDebe tener entre 8 y 12 caracteres, e incluir al menos:\n- Una letra mayúscula\n- Una letra minúscula\n- Un número", "Seguridad Débil", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (usuarioService.modificarUsuario(idUsuarioSeleccionado, nombre, correo, password, idRol)) {
                JOptionPane.showMessageDialog(this, "✅ Usuario modificado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                refrescarTabla(); limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "❌ No se pudo actualizar el usuario.\nRevisa que el correo no entre en conflicto con otro.", "Error de Actualización", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            if (idUsuarioSeleccionado == -1) {
                JOptionPane.showMessageDialog(this, "⚠️ Selecciona un usuario de la tabla primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "¿Dar de baja definitiva a este usuario?", "Advertencia Crítica", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                String resultado = usuarioService.eliminarUsuario(idUsuarioSeleccionado);
                switch (resultado) {
                    case "SUCCESS":
                        JOptionPane.showMessageDialog(this, "🗑️ Usuario eliminado correctamente y registrado en Bitácora.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        refrescarTabla(); limpiarFormulario(); break;
                    case "ERROR_MISMO_USUARIO":
                        JOptionPane.showMessageDialog(this, "⛔ Operación denegada:\nNo puedes eliminar tu propia cuenta mientras la sesión está activa.", "Acción Denegada", JOptionPane.ERROR_MESSAGE); break;
                    case "ERROR_ADMIN_MAESTRO":
                        JOptionPane.showMessageDialog(this, "⛔ Protección del Sistema:\nEl Administrador Maestro (ID 1) no puede ser eliminado bajo ninguna circunstancia.", "Acción Denegada", JOptionPane.ERROR_MESSAGE); break;
                    case "ERROR_FK_USO":
                        JOptionPane.showMessageDialog(this, "⚠️ Error de Integridad:\nEste usuario tiene movimientos registrados en la Bitácora. No puede ser borrado para preservar el historial.", "No se puede eliminar", JOptionPane.WARNING_MESSAGE); break;
                    default:
                        JOptionPane.showMessageDialog(this, "❌ Ocurrió un error en la base de datos o el ID no fue encontrado.", "Error del Sistema", JOptionPane.ERROR_MESSAGE); break;
                }
            }
        });

        btnExportar.addActionListener(e -> {
            if (idUsuarioSeleccionado == -1) {
                JOptionPane.showMessageDialog(this, "⚠️ Selecciona un usuario de la tabla primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            usuarioService.exportarCredencialesPdf(idUsuarioSeleccionado);
            JOptionPane.showMessageDialog(this, "📄 PDF generado con éxito en la raíz del proyecto.", "Exportación PDF", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0); 
        List<Usuario> lista = usuarioService.listarUsuarios(1); 
        if (lista != null) {
            for (Usuario u : lista) {
                String nombreRol = (u.getIdRol() == 1) ? "SISTEMA" : "ESCOLAR"; 
                modeloTabla.addRow(new Object[]{u.getIdUsuario(), u.getNombre(), u.getCorreo(), nombreRol});
            }
        }
    }

    private void cargarDatosEnFormulario() {
        int fila = tablaUsuarios.getSelectedRow();
        idUsuarioSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        txtCorreo.setText((String) modeloTabla.getValueAt(fila, 2));
        txtPassword.setText(""); 
        String rolStr = (String) modeloTabla.getValueAt(fila, 3);
        cmbRol.setSelectedIndex(rolStr.equals("SISTEMA") ? 0 : 1);
    }

    private void limpiarFormulario() {
        idUsuarioSeleccionado = -1;
        tablaUsuarios.clearSelection();
        txtNombre.setText("");
        txtCorreo.setText("");
        txtPassword.setText("");
        cmbRol.setSelectedIndex(0);
    }
}