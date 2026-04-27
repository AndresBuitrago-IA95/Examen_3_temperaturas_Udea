
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.SpinnerDateModel;
import javax.swing.WindowConstants;

import controladores.TemperaturaControlador;
import modelos.Temperatura;
import servicios.TemperaturaServicio;

public class FrmTemperaturas extends JFrame {

    private JSpinner dccDesde, dccHasta, dccEspecifica;
    private JTabbedPane tpResultados;
    private JPanel pnlGrafica;
    private JPanel pnlExtremos;

    private List<Temperatura> datos;

    public FrmTemperaturas() {
        setTitle("Análisis de Temperaturas - UDEA");
        setSize(800, 500);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Barra de Herramientas
        JToolBar tb = new JToolBar();
        
        JButton btnGraficar = new JButton();
        btnGraficar.setIcon(new ImageIcon(getClass().getResource("/iconos/Grafica.png")));
        btnGraficar.setToolTipText("Graficar Promedios por Ciudad");
        btnGraficar.addActionListener(e -> btnGraficarClick());
        tb.add(btnGraficar);

        JButton btnExtremos = new JButton();
        btnExtremos.setIcon(new ImageIcon(getClass().getResource("/iconos/Datos.png")));
        btnExtremos.setToolTipText("Ver Ciudad Más/Menos Calurosa");
        btnExtremos.addActionListener(e -> btnExtremosClick());
        tb.add(btnExtremos);

        tb.addSeparator();

        JButton btnCargarCSV = new JButton("📂 Cargar CSV");
        btnCargarCSV.setToolTipText("Cargar archivo CSV de temperaturas");
        btnCargarCSV.addActionListener(e -> btnCargarCSVClick());
        tb.add(btnCargarCSV);

        // Panel de Datos (Selectores de Fecha)
        JPanel pnlDatos = new JPanel();
        pnlDatos.setLayout(null);
        pnlDatos.setPreferredSize(new Dimension(800, 50));
        pnlDatos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setBounds(10, 10, 50, 25);
        pnlDatos.add(lblDesde);

        dccDesde = new JSpinner(new SpinnerDateModel());
        dccDesde.setEditor(new JSpinner.DateEditor(dccDesde, "dd/MM/yyyy"));
        dccDesde.setBounds(60, 10, 100, 25);
        pnlDatos.add(dccDesde);

        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setBounds(170, 10, 50, 25);
        pnlDatos.add(lblHasta);

        dccHasta = new JSpinner(new SpinnerDateModel());
        dccHasta.setEditor(new JSpinner.DateEditor(dccHasta, "dd/MM/yyyy"));
        dccHasta.setBounds(220, 10, 100, 25);
        pnlDatos.add(dccHasta);

        JLabel lblEspecifica = new JLabel("Fecha Específica:");
        lblEspecifica.setBounds(350, 10, 110, 25);
        pnlDatos.add(lblEspecifica);

        dccEspecifica = new JSpinner(new SpinnerDateModel());
        dccEspecifica.setEditor(new JSpinner.DateEditor(dccEspecifica, "dd/MM/yyyy"));
        dccEspecifica.setBounds(460, 10, 100, 25);
        pnlDatos.add(dccEspecifica);

        // Panel Central con Pestañas
        pnlGrafica = new JPanel();
        pnlExtremos = new JPanel();

        tpResultados = new JTabbedPane();
        tpResultados.addTab("Gráfica de Promedios", pnlGrafica);
        tpResultados.addTab("Ciudad Más/Menos Calurosa", pnlExtremos);

        // Layout Principal
        JPanel pnlContenido = new JPanel();
        pnlContenido.setLayout(new BoxLayout(pnlContenido, BoxLayout.Y_AXIS));
        pnlContenido.add(pnlDatos);
        pnlContenido.add(tpResultados);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlContenido, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String[] posiblesRutas = {
            "src/datos/Temperaturas.csv",
            "datos/Temperaturas.csv",
            System.getProperty("user.dir") + "/src/datos/Temperaturas.csv",
            System.getProperty("user.dir") + "/datos/Temperaturas.csv"
        };

        String rutaFinal = posiblesRutas[0];
        for (String r : posiblesRutas) {
            if (new File(r).exists()) {
                rutaFinal = r;
                break;
            }
        }
        datos = TemperaturaServicio.getDatos(rutaFinal);
    }

    private LocalDate spinnerToLocalDate(JSpinner spinner) {
        Date date = (Date) spinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void btnGraficarClick() {
        LocalDate desde = spinnerToLocalDate(dccDesde);
        LocalDate hasta = spinnerToLocalDate(dccHasta);
        
        TemperaturaControlador.graficarPromedios(pnlGrafica, datos, desde, hasta);
        tpResultados.setSelectedIndex(0);
    }

    private void btnExtremosClick() {
        LocalDate fecha = spinnerToLocalDate(dccEspecifica);
        
        TemperaturaControlador.mostrarExtremos(pnlExtremos, datos, fecha);
        tpResultados.setSelectedIndex(1);
    }

    private void btnCargarCSVClick() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar archivo CSV de temperaturas");
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));

        int resultado = fc.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = fc.getSelectedFile();
            datos = TemperaturaServicio.getDatos(archivo.getAbsolutePath());

            if (datos.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar datos del archivo seleccionado.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Se cargaron " + datos.size() + " registros correctamente.",
                    "CSV Cargado", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}
