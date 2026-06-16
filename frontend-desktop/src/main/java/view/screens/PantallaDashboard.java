// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import com.stocke.model.DetalleInventario;
import com.stocke.model.Espacio;
import com.stocke.service.BitacoraService;
import com.stocke.service.CatalogoRecursoService;
import com.stocke.service.ConfiguracionService;
import com.stocke.service.EspacioService;
import com.stocke.service.UsuarioService;

public class PantallaDashboard extends JPanel {
    private MainFrame ventanaPrincipal;
    private String rolUsuario;

    private CardLayout gestorVistasCentrales;
    private JPanel areaTrabajo;
    private JLabel lblModuloActual;
    
    // Etiquetas de métricas dinámicas SISTEMA
    private JLabel lblUsuariosActivos;
    private JLabel lblRegistrosCatalogo;
    private JLabel lblUmbralCritico;
    private JLabel lblUltimaAuditoria;

    // Etiquetas de métricas dinámicas ESCOLAR
    private JLabel lblTotalEspacios;
    private JLabel lblInventarioActivo;
    private JLabel lblInventarioDanado;
    private JLabel lblEstadoGeneral;

    // Servicios
    private UsuarioService usuarioService = new UsuarioService();
    private BitacoraService bitacoraService = new BitacoraService();
    private ConfiguracionService configuracionService = new ConfiguracionService();
    private CatalogoRecursoService catalogoRecursoService = new CatalogoRecursoService();
    private EspacioService espacioService = new EspacioService();

    // Paleta de Colores
    private final Color COLOR_SIDEBAR = new Color(13, 110, 253); 
    private final Color COLOR_BOTON = new Color(11, 94, 215);    
    private final Color COLOR_HOVER = new Color(9, 75, 172);     
    private final Color COLOR_FONDO_PROG = new Color(18, 18, 18);
    private final Color COLOR_TARJETA = new Color(30, 30, 30);

    public PantallaDashboard(MainFrame ventanaPrincipal, String rolUsuario) {
        this.ventanaPrincipal = ventanaPrincipal;
        this.rolUsuario = rolUsuario; 
        
        setLayout(new BorderLayout()); 
        setBackground(COLOR_FONDO_PROG); 

        // --- ÁREA CENTRAL ---
        JPanel contenedorCentral = new JPanel(new BorderLayout());
        contenedorCentral.setBackground(COLOR_FONDO_PROG);
        
        // Header Superior
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 30, 30)); 
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(1000, 70));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(50, 50, 50)),
            BorderFactory.createEmptyBorder(0, 30, 0, 30)
        ));

        lblModuloActual = new JLabel("Panel General de Operaciones");
        lblModuloActual.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblModuloActual.setForeground(new Color(230, 230, 230)); 
        header.add(lblModuloActual, BorderLayout.WEST);

        contenedorCentral.add(header, BorderLayout.NORTH);

        // Área de Trabajo principal utilizando CardLayout
        gestorVistasCentrales = new CardLayout();
        areaTrabajo = new JPanel(gestorVistasCentrales);
        areaTrabajo.setBackground(COLOR_FONDO_PROG);
        
        JPanel panelInicio = new JPanel(new BorderLayout()); 
        panelInicio.setBackground(COLOR_FONDO_PROG);

        if ("SISTEMA".equals(rolUsuario)) {
            panelInicio.add(construirDashboardSistema(), BorderLayout.CENTER);
        } else if ("ESCOLAR".equals(rolUsuario)) {
            panelInicio.add(construirDashboardEscolar(), BorderLayout.CENTER);
        }
        
        areaTrabajo.add(panelInicio, "INICIO");
        
        // Inyección de Módulos
        if ("SISTEMA".equals(rolUsuario)) {
            areaTrabajo.add(new PanelGestionUsuarios(), "GESTION_USUARIOS");
            areaTrabajo.add(new PanelCatalogosMaestros(), "CATALOGOS"); 
            areaTrabajo.add(new PanelAuditoriaYBajas(), "AUDITORIA");
            areaTrabajo.add(new PanelParametrosGlobales(), "PARAMETROS");
        } else if ("ESCOLAR".equals(rolUsuario)) {
            areaTrabajo.add(new PanelGestionEspacios(), "ESPACIOS"); 
            areaTrabajo.add(new PanelInventarioActivos(), "ACTIVOS");
            areaTrabajo.add(new PanelTransferencias(), "TRANSFERENCIAS");
            areaTrabajo.add(new PanelConsultarDashboard(), "SEMAFORO");
            areaTrabajo.add(new PanelReportesInfraestructura(), "REPORTES");
        }

        contenedorCentral.add(areaTrabajo, BorderLayout.CENTER);

        // --- BARRA LATERAL IZQUIERDA ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(COLOR_SIDEBAR); 
        sidebar.setPreferredSize(new Dimension(280, 720));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        
        JPanel panelLogo = new JPanel();
        panelLogo.setBackground(COLOR_SIDEBAR); 
        panelLogo.setMaximumSize(new Dimension(280, 120));
        
        JLabel lblMarca = new JLabel("Stock-E");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 38));
        lblMarca.setForeground(Color.WHITE); 
        panelLogo.add(lblMarca);
        panelLogo.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
        sidebar.add(panelLogo);

        JLabel lblSubRol = new JLabel("Modo: " + rolUsuario);
        lblSubRol.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblSubRol.setForeground(new Color(230, 242, 255));
        lblSubRol.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblSubRol);
        sidebar.add(Box.createVerticalStrut(25));

        // Botones
        JButton btnInicio = crearBotonRedondeado("Panel General", COLOR_BOTON, COLOR_HOVER);
        btnInicio.addActionListener(e -> cambiarVistaInterna("INICIO", "Panel General de Operaciones"));
        sidebar.add(btnInicio);
        sidebar.add(Box.createVerticalStrut(15));

        if ("SISTEMA".equals(rolUsuario)) {
            JButton btnUsuarios = crearBotonRedondeado("Gestión de Usuarios", COLOR_BOTON, COLOR_HOVER);
            btnUsuarios.addActionListener(e -> cambiarVistaInterna("GESTION_USUARIOS", "Directorio y Control de Usuarios"));
            sidebar.add(btnUsuarios); sidebar.add(Box.createVerticalStrut(15));

            JButton btnCatalogos = crearBotonRedondeado("Catálogos Maestros", COLOR_BOTON, COLOR_HOVER);
            btnCatalogos.addActionListener(e -> cambiarVistaInterna("CATALOGOS", "Gestión de Catálogos del Sistema"));
            sidebar.add(btnCatalogos); sidebar.add(Box.createVerticalStrut(15));
            
            JButton btnAuditoria = crearBotonRedondeado("Auditoría y Bajas", COLOR_BOTON, COLOR_HOVER);
            btnAuditoria.addActionListener(e -> cambiarVistaInterna("AUDITORIA", "Auditoría de Movimientos"));
            sidebar.add(btnAuditoria); sidebar.add(Box.createVerticalStrut(15));
            
            JButton btnParametros = crearBotonRedondeado("Parámetros Globales", COLOR_BOTON, COLOR_HOVER);
            btnParametros.addActionListener(e -> cambiarVistaInterna("PARAMETROS", "Configuración Global del Sistema"));
            sidebar.add(btnParametros); sidebar.add(Box.createVerticalStrut(15));
        }

        if ("ESCOLAR".equals(rolUsuario)) {
            JButton btnEspacios = crearBotonRedondeado("Gestión de Espacios", COLOR_BOTON, COLOR_HOVER);
            btnEspacios.addActionListener(e -> cambiarVistaInterna("ESPACIOS", "Gestión de Espacios Físicos"));
            sidebar.add(btnEspacios); sidebar.add(Box.createVerticalStrut(15));
            
            JButton btnActivos = crearBotonRedondeado("Inventario de Activos", COLOR_BOTON, COLOR_HOVER);
            btnActivos.addActionListener(e -> cambiarVistaInterna("ACTIVOS", "Inventario de Activos Físicos"));
            sidebar.add(btnActivos); sidebar.add(Box.createVerticalStrut(15));
            
            JButton btnTransf = crearBotonRedondeado("Transferir Recursos", COLOR_BOTON, COLOR_HOVER);
            btnTransf.addActionListener(e -> cambiarVistaInterna("TRANSFERENCIAS", "Módulo de Transferencias"));
            sidebar.add(btnTransf); sidebar.add(Box.createVerticalStrut(15));

            JButton btnSemaforo = crearBotonRedondeado("Consultar Dashboard", COLOR_BOTON, COLOR_HOVER);
            btnSemaforo.addActionListener(e -> cambiarVistaInterna("SEMAFORO", "Dashboard de Disponibilidad (Semáforo)"));
            sidebar.add(btnSemaforo); sidebar.add(Box.createVerticalStrut(15));
            
            JButton btnReportes = crearBotonRedondeado("Reportes de Infraestructura", COLOR_BOTON, COLOR_HOVER);
            btnReportes.addActionListener(e -> cambiarVistaInterna("REPORTES", "Exportación de Reportes"));
            sidebar.add(btnReportes); sidebar.add(Box.createVerticalStrut(15));
        }

        sidebar.add(Box.createVerticalGlue()); 

        Color colorFondoSalir = new Color(204, 39, 39); 
        Color colorHoverSalir = new Color(242, 53, 53); 
        JButton btnSalir = crearBotonRedondeado("Cerrar Sesión", colorFondoSalir, colorHoverSalir);
        btnSalir.addActionListener(e -> ventanaPrincipal.ejecutarCerrarSesion()); 
        sidebar.add(btnSalir);
        sidebar.add(Box.createVerticalStrut(30)); 

        add(sidebar, BorderLayout.WEST);
        add(contenedorCentral, BorderLayout.CENTER);
    }

    private void cambiarVistaInterna(String idVista, String tituloHeader) {
        gestorVistasCentrales.show(areaTrabajo, idVista);
        lblModuloActual.setText(tituloHeader);
    }

    private JButton crearBotonRedondeado(String texto, Color colorFondo, Color colorHover) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? colorHover : colorFondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22); 
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false); 
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(245, 45)); 
        btn.setAlignmentX(Component.CENTER_ALIGNMENT); 
        return btn;
    }

    // =========================================================
    // LÓGICA Y CONSTRUCCIÓN DEL DASHBOARD - SISTEMA (Admin General)
    // =========================================================

    private JPanel construirDashboardSistema() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(COLOR_FONDO_PROG);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel lblTitulo = new JLabel("Estado de Infraestructura y Software Global");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(51, 153, 255));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        JPanel contenedorTarjetas = new JPanel(new GridBagLayout());
        contenedorTarjetas.setBackground(COLOR_FONDO_PROG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;

        lblUsuariosActivos = new JLabel("Cargando métricas...");
        lblRegistrosCatalogo = new JLabel("Cargando estructuras...");
        lblUmbralCritico = new JLabel("Cargando parámetros...");
        lblUltimaAuditoria = new JLabel("Cargando logs...");

        gbc.gridx = 0; gbc.gridy = 0;
        contenedorTarjetas.add(crearTarjetaMetrica("Control de Accesos", lblUsuariosActivos, "Gestionar", 
                e -> cambiarVistaInterna("GESTION_USUARIOS", "Directorio y Control de Usuarios")), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        contenedorTarjetas.add(crearTarjetaMetrica("Diccionarios Maestros", lblRegistrosCatalogo, "Configurar", 
                e -> cambiarVistaInterna("CATALOGOS", "Gestión de Catálogos del Sistema")), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        contenedorTarjetas.add(crearTarjetaMetrica("Algoritmo de Disponibilidad", lblUmbralCritico, "Ajustar Umbral", 
                e -> cambiarVistaInterna("PARAMETROS", "Configuración Global del Sistema")), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        contenedorTarjetas.add(crearTarjetaMetrica("Trazabilidad y Seguridad", lblUltimaAuditoria, "Revisar Historial", 
                e -> cambiarVistaInterna("AUDITORIA", "Auditoría de Movimientos")), gbc);

        panelPrincipal.add(contenedorTarjetas, BorderLayout.CENTER);

        cargarDatosDashboardSistema();

        return panelPrincipal;
    }

    private void cargarDatosDashboardSistema() {
        new Thread(() -> {
            try {
                int totalUsuarios = usuarioService.obtenerTotalUsuarios();
                int totalCatalogos = catalogoRecursoService.obtenerTotalRecursos(); 
                double umbral = configuracionService.obtenerIndiceCriticoActual(); 
                String ultimaActividad = bitacoraService.obtenerUltimoLog();
                
                javax.swing.SwingUtilities.invokeLater(() -> {
                    lblUsuariosActivos.setText("👤 Usuarios Activos: " + totalUsuarios);
                    lblRegistrosCatalogo.setText("🗂️ Registros en Catálogo: " + totalCatalogos);
                    lblUmbralCritico.setText("⚙️ Umbral Crítico Actual: " + umbral);
                    lblUltimaAuditoria.setText("🛡️ Log: " + ultimaActividad);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    // =========================================================
    // LÓGICA Y CONSTRUCCIÓN DEL DASHBOARD - ESCOLAR (Admin Plantel)
    // =========================================================

    private JPanel construirDashboardEscolar() {
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(COLOR_FONDO_PROG);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel lblTitulo = new JLabel("Resumen Operativo del Plantel");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(51, 153, 255));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        JPanel contenedorTarjetas = new JPanel(new GridBagLayout());
        contenedorTarjetas.setBackground(COLOR_FONDO_PROG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;

        lblTotalEspacios = new JLabel("⏳ Cargando espacios...");
        lblInventarioActivo = new JLabel("⏳ Calculando unidades...");
        lblInventarioDanado = new JLabel("⏳ Verificando daños...");
        lblEstadoGeneral = new JLabel("⏳ Analizando índices...");

        gbc.gridx = 0; gbc.gridy = 0;
        contenedorTarjetas.add(crearTarjetaMetrica("Infraestructura Física", lblTotalEspacios, "Gestionar Espacios", 
                e -> cambiarVistaInterna("ESPACIOS", "Gestión de Espacios Físicos")), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        contenedorTarjetas.add(crearTarjetaMetrica("Estado de Recursos Activos", lblInventarioActivo, "Consultar Inventario", 
                e -> cambiarVistaInterna("ACTIVOS", "Inventario de Activos Físicos")), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        contenedorTarjetas.add(crearTarjetaMetrica("Atención y Mantenimiento", lblInventarioDanado, "Resolver Bajas", 
                e -> cambiarVistaInterna("ACTIVOS", "Inventario de Activos Físicos")), gbc); // Apunta a Inventario para que ahí dé de baja

        gbc.gridx = 1; gbc.gridy = 1;
        contenedorTarjetas.add(crearTarjetaMetrica("Salud del Sistema", lblEstadoGeneral, "Exportar Reportes", 
                e -> cambiarVistaInterna("REPORTES", "Exportación de Reportes")), gbc);

        panelPrincipal.add(contenedorTarjetas, BorderLayout.CENTER);

        cargarDatosDashboardEscolar();

        return panelPrincipal;
    }

    private void cargarDatosDashboardEscolar() {
        new SwingWorker<Void, Void>() {
            int totalEspacios = 0;
            int totalActivos = 0;
            int totalDanados = 0; // Inactivos + Bajas
            boolean requiereAtencion = false;

            @Override
            protected Void doInBackground() throws Exception {
                // 1. Obtener todos los espacios del plantel de la base de datos
                List<Espacio> espacios = espacioService.obtenerTodosPorPlantel();
                
                if (espacios != null) {
                    totalEspacios = espacios.size();

                    // 2. Iterar sobre los espacios para consolidar el inventario total
                    for (Espacio e : espacios) {
                        List<DetalleInventario> inventario = espacioService.obtenerInventarioFisicoUI(e.getIdEspacio());
                        for (DetalleInventario d : inventario) {
                            totalActivos += d.activos;
                            totalDanados += (d.inactivos + d.bajas);
                            
                            // Lógica predictiva: Si hay muchos inactivos, marcamos alerta
                            if (d.inactivos > 0) {
                                requiereAtencion = true;
                            }
                        }
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    // Actualizar la interfaz gráfica con los resultados
                    lblTotalEspacios.setText("✅ Espacios Administrados: " + totalEspacios);
                    lblTotalEspacios.setForeground(Color.WHITE);
                    
                    lblInventarioActivo.setText("🟢 Unidades Funcionales: " + totalActivos);
                    lblInventarioActivo.setForeground(new Color(46, 204, 113)); // Verde
                    
                    if (totalDanados > 0) {
                        lblInventarioDanado.setText("🔴 Requieren Atención/Baja: " + totalDanados);
                        lblInventarioDanado.setForeground(new Color(231, 76, 60)); // Rojo
                    } else {
                        lblInventarioDanado.setText("✅ 0 Unidades dañadas");
                        lblInventarioDanado.setForeground(new Color(46, 204, 113));
                    }

                    if (requiereAtencion) {
                        lblEstadoGeneral.setText("⚠️ Revisar índices de disponibilidad.");
                        lblEstadoGeneral.setForeground(new Color(241, 196, 15)); // Amarillo advertencia
                    } else {
                        lblEstadoGeneral.setText("✅ Infraestructura operando con eficiencia.");
                        lblEstadoGeneral.setForeground(new Color(46, 204, 113));
                    }

                } catch (Exception ex) {
                    System.err.println("Error actualizando el Dashboard Escolar: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // =========================================================
    // MÉTODO AUXILIAR PARA DIBUJAR TARJETAS (USADO POR AMBOS ROLES)
    // =========================================================

    private JPanel crearTarjetaMetrica(String tituloTarjeta, JLabel lblDato, String textoBoton, java.awt.event.ActionListener accion) {
        JPanel tarjeta = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_TARJETA);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(60, 60, 60));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        tarjeta.setPreferredSize(new Dimension(320, 160));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel(tituloTarjeta);
        lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblTitulo.setForeground(new Color(160, 160, 160));
        tarjeta.add(lblTitulo, BorderLayout.NORTH);

        lblDato.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblDato.setForeground(Color.WHITE);
        lblDato.setHorizontalAlignment(SwingConstants.LEFT);
        tarjeta.add(lblDato, BorderLayout.CENTER);

        JButton btnAccion = new JButton(textoBoton) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? COLOR_HOVER : COLOR_BOTON);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btnAccion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAccion.setForeground(Color.WHITE);
        btnAccion.setFocusPainted(false);
        btnAccion.setContentAreaFilled(false);
        btnAccion.setBorderPainted(false);
        btnAccion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAccion.setPreferredSize(new Dimension(160, 35)); // Ligeramente más ancho para textos largos
        btnAccion.addActionListener(accion);

        JPanel contenedorBoton = new JPanel(new BorderLayout());
        contenedorBoton.setOpaque(false);
        contenedorBoton.add(btnAccion, BorderLayout.EAST);
        tarjeta.add(contenedorBoton, BorderLayout.SOUTH);

        return tarjeta;
    }
}