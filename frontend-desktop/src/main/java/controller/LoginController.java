// Comentario de archivo: Controlador que coordina acciones de la vista con los servicios de la aplicacion.
package controller;

import javax.swing.JOptionPane;

import com.stocke.model.Sesion;
import com.stocke.service.UsuarioService;
 
import view.screens.MainFrame;
import view.screens.PantallaLogin;

public class LoginController {
    private PantallaLogin vista;
    private MainFrame ventanaPrincipal;
    private UsuarioService usuarioService;

    public LoginController(PantallaLogin vista, MainFrame ventanaPrincipal) {
        this.vista = vista;
        this.ventanaPrincipal = ventanaPrincipal;
        this.usuarioService = new UsuarioService(); 
    }

    public void intentarLogin() {
        String correo = vista.getCorreo();
        String password = vista.getPassword();

        if (correo.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "⚠️ Ingresa tus credenciales.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean loginExitoso = usuarioService.iniciarSesion(correo, password);

            if (loginExitoso) {
                int idRol = Sesion.getUsuario().getIdRol(); 
                String rolObtenido = (idRol == 1) ? "SISTEMA" : (idRol == 2) ? "ESCOLAR" : "DESCONOCIDO";
                
                ventanaPrincipal.mostrarDashboard(rolObtenido);
            } else {
                JOptionPane.showMessageDialog(vista, "❌ Credenciales incorrectas.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "❌ Error de conexión a la Base de Datos.", "Fallo Crítico", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}