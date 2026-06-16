// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import controller.LoginController;

public class PantallaLogin extends JPanel {
    private JTextField txtCorreo;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private LoginController controlador;

    public PantallaLogin(MainFrame ventanaPrincipal) {
        this.controlador = new LoginController(this, ventanaPrincipal);
        setLayout(new BorderLayout());

        // Lado Izquierdo (Azul Profundo)
        JPanel panelIzquierdo = new JPanel();
        panelIzquierdo.setBackground(new Color(26, 35, 126)); 
        panelIzquierdo.setPreferredSize(new Dimension(450, 720));
        panelIzquierdo.setLayout(new GridBagLayout());
        
        JLabel lblLogo = new JLabel("Stock-E");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 72));
        lblLogo.setForeground(Color.WHITE);
        
        JLabel lblSlogan = new JLabel("Gestión Eficiente de Inventarios");
        lblSlogan.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        lblSlogan.setForeground(new Color(200, 200, 200)); 

        GridBagConstraints gbcL = new GridBagConstraints();
        gbcL.gridy = 0; panelIzquierdo.add(lblLogo, gbcL);
        gbcL.gridy = 1; panelIzquierdo.add(lblSlogan, gbcL);

        // Lado Derecho (Dark Mode)
        JPanel panelDerecho = new JPanel();
        panelDerecho.setBackground(new Color(18, 18, 18));
        panelDerecho.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel lblTitulo = new JLabel("Inicio de Sesión");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitulo.setForeground(Color.WHITE);

        Font fontInput = new Font("Segoe UI", Font.PLAIN, 16);
        Color colorFondoInput = new Color(45, 45, 45);

        txtCorreo = new JTextField(20);
        txtCorreo.setFont(fontInput);
        txtCorreo.setForeground(Color.WHITE);
        txtCorreo.setBackground(colorFondoInput);
        txtCorreo.setCaretColor(Color.WHITE);
        txtCorreo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        txtPassword = new JPasswordField(20);
        txtPassword.setFont(fontInput);
        txtPassword.setForeground(Color.WHITE);
        txtPassword.setBackground(colorFondoInput);
        txtPassword.setCaretColor(Color.WHITE);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        btnIngresar = new JButton("ACCEDER");
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIngresar.setContentAreaFilled(false); 
        btnIngresar.setOpaque(true);
        btnIngresar.setBackground(new Color(41, 121, 255)); 
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorder(BorderFactory.createEmptyBorder());
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setPreferredSize(new Dimension(100, 50));

        gbc.insets = new Insets(0, 60, 40, 60);
        gbc.gridy = 0; panelDerecho.add(lblTitulo, gbc);
        
        JLabel tagCorreo = new JLabel("Correo Electrónico");
        tagCorreo.setForeground(new Color(180, 180, 180));
        gbc.insets = new Insets(0, 60, 5, 60);
        gbc.gridy = 1; panelDerecho.add(tagCorreo, gbc);
        
        gbc.insets = new Insets(0, 60, 25, 60);
        gbc.gridy = 2; panelDerecho.add(txtCorreo, gbc);
        
        JLabel tagPass = new JLabel("Contraseña");
        tagPass.setForeground(new Color(180, 180, 180));
        gbc.insets = new Insets(0, 60, 5, 60);
        gbc.gridy = 3; panelDerecho.add(tagPass, gbc);
        
        gbc.insets = new Insets(0, 60, 35, 60);
        gbc.gridy = 4; panelDerecho.add(txtPassword, gbc);
        
        gbc.insets = new Insets(0, 60, 10, 60);
        gbc.gridy = 5; panelDerecho.add(btnIngresar, gbc);

        add(panelIzquierdo, BorderLayout.WEST);
        add(panelDerecho, BorderLayout.CENTER);

        btnIngresar.addActionListener(e -> controlador.intentarLogin());
    }

    public String getCorreo() { return txtCorreo.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public void limpiarCampos() {
        txtCorreo.setText("");
        txtPassword.setText("");
    }
}