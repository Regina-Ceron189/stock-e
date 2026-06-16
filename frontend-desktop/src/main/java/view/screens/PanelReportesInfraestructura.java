// Comentario de archivo: Pantalla o dialogo Swing que construye la interfaz visual y conecta eventos con servicios.
// Nota Swing: los colores, fuentes, bordes y layouts de este archivo controlan la apariencia sin cambiar la logica de negocio.
package view.screens;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import com.stocke.model.Espacio;
import com.stocke.service.EspacioService;

public class PanelReportesInfraestructura extends JPanel {

    private EspacioService espacioService = new EspacioService();
    private JComboBox<EspacioComboItem> comboEspacios;
    private JButton btnGenerarReporte;

    public PanelReportesInfraestructura() {
        setLayout(new GridBagLayout());
        setBackground(new Color(18, 18, 18)); // Tema oscuro

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 25, 15);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Selector de Espacio (Requerido por tu EspacioService)
        JLabel lblInstruccion = new JLabel("Selecciona el espacio físico para exportar su inventario:");
        lblInstruccion.setForeground(new Color(200, 200, 200));
        lblInstruccion.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gbc.gridy = 0;
        add(lblInstruccion, gbc);

        comboEspacios = new JComboBox<>();
        comboEspacios.setPreferredSize(new Dimension(350, 40));
        comboEspacios.setBackground(new Color(45, 45, 45));
        comboEspacios.setForeground(Color.WHITE);
        comboEspacios.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = 1;
        add(comboEspacios, gbc);

        // 2. Botón de Generación
        btnGenerarReporte = new JButton("Generar Reporte (PDF)");
        btnGenerarReporte.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnGenerarReporte.setBackground(new Color(231, 76, 60)); // Color de acción
        btnGenerarReporte.setForeground(Color.WHITE);
        btnGenerarReporte.setFocusPainted(false);
        btnGenerarReporte.setPreferredSize(new Dimension(350, 50));
        gbc.gridy = 2;
        add(btnGenerarReporte, gbc);

        // Cargar los espacios directo de la base
        cargarEspacios();

        // 3. Acción del Botón con SwingWorker
        btnGenerarReporte.addActionListener(e -> {
            EspacioComboItem seleccionado = (EspacioComboItem) comboEspacios.getSelectedItem();
            
            if (seleccionado == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un espacio válido.", "Faltan datos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Bloquear interfaz para evitar múltiples clics
            btnGenerarReporte.setEnabled(false);
            btnGenerarReporte.setText("Generando documento...");
            setCursor(new Cursor(Cursor.WAIT_CURSOR));

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    // Llamada directa a tu servicio. El PDF se guarda en la carpeta del proyecto.
                    espacioService.exportarReporteInfraestructuraPdf(seleccionado.getId());
                    return null;
                }

                @Override
                protected void done() {
                    // Restaurar interfaz
                    btnGenerarReporte.setEnabled(true);
                    btnGenerarReporte.setText("Generar Reporte (PDF)");
                    setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    
                    JOptionPane.showMessageDialog(null, 
                        "El reporte se ha generado correctamente.\nBusca el archivo 'Reporte_Infraestructura_Espacio_" + seleccionado.getId() + ".pdf' en la carpeta de tu proyecto.", 
                        "Operación Completada", JOptionPane.INFORMATION_MESSAGE);
                }
            }.execute();
        });
    }

    private void cargarEspacios() {
        List<Espacio> lista = espacioService.obtenerTodosPorPlantel();
        if (lista != null) {
            for (Espacio e : lista) {
                comboEspacios.addItem(new EspacioComboItem(e.getIdEspacio(), e.getNombre()));
            }
        }
    }

    // Clase auxiliar estricta para manejar los IDs en el JComboBox
    class EspacioComboItem {
        private int id;
        private String nombre;

        public EspacioComboItem(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        public int getId() { return id; }

        @Override
        public String toString() { return nombre; }
    }
}