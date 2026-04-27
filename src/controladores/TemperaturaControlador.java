package controladores;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import modelos.Temperatura;
import servicios.TemperaturaServicio;

public class TemperaturaControlador {

    public static void graficarPromedios(JPanel panel, List<Temperatura> datos, LocalDate desde, LocalDate hasta) {
        Map<String, Double> promedios = TemperaturaServicio.getPromediosPorCiudad(datos, desde, hasta);

        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (promedios.isEmpty()) {
                    g.drawString("No hay datos para el rango seleccionado", 20, 20);
                    return;
                }

                int width = getWidth();
                int height = getHeight();
                int padding = 60;
                int barAreaWidth = width - 2 * padding;
                int barAreaHeight = height - 2 * padding;
                
                int barWidth = barAreaWidth / promedios.size();
                double maxVal = promedios.values().stream().max(Double::compare).orElse(1.0);
                if (maxVal <= 0) maxVal = 1.0;

                int i = 0;
                for (Map.Entry<String, Double> entry : promedios.entrySet()) {
                    int barHeight = (int) ((entry.getValue() / maxVal) * barAreaHeight);
                    int x = padding + i * barWidth;
                    int y = height - padding - barHeight;

                    // Bar
                    g.setColor(new Color(100, 149, 237));
                    g.fillRect(x + 10, y, barWidth - 20, barHeight);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x + 10, y, barWidth - 20, barHeight);

                    // Text
                    g.setFont(new Font("SansSerif", Font.BOLD, 11));
                    String label = entry.getKey();
                    int labelWidth = g.getFontMetrics().stringWidth(label);
                    g.drawString(label, x + (barWidth - labelWidth) / 2, height - padding + 20);
                    
                    String val = String.format("%.1f°C", entry.getValue());
                    int valWidth = g.getFontMetrics().stringWidth(val);
                    g.drawString(val, x + (barWidth - valWidth) / 2, y - 5);
                    i++;
                }
                
                // Axes
                g.setColor(Color.BLACK);
                g.drawLine(padding, height - padding, width - padding, height - padding);
                g.drawLine(padding, padding, padding, height - padding);
                
                g.drawString("Ciudad", width/2, height - 10);
                g.drawString("Temp", 10, padding - 10);
            }
        };
        chartPanel.setBackground(Color.WHITE);

        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(chartPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }

    public static void mostrarExtremos(JPanel panel, List<Temperatura> datos, LocalDate fecha) {
        Optional<Temperatura> masCalurosa = TemperaturaServicio.getMasCalurosa(datos, fecha);
        Optional<Temperatura> menosCalurosa = TemperaturaServicio.getMenosCalurosa(datos, fecha);

        panel.removeAll();
        panel.setLayout(new BorderLayout());

        String mensaje;
        if (masCalurosa.isPresent() && menosCalurosa.isPresent()) {
            mensaje = "<html><body style='text-align: center; padding: 20px;'>"
                    + "<h1>Extremos para el " + fecha + "</h1>"
                    + "<p style='font-size: 14pt;'>🔥 <b>Ciudad más calurosa:</b> " + masCalurosa.get().getCiudad() + " (" + masCalurosa.get().getValor() + "°C)</p>"
                    + "<p style='font-size: 14pt;'>❄️ <b>Ciudad menos calurosa:</b> " + menosCalurosa.get().getCiudad() + " (" + menosCalurosa.get().getValor() + "°C)</p>"
                    + "</body></html>";

        } else {
            mensaje = "<html><body style='text-align: center; padding: 20px;'><h2>No hay datos para la fecha seleccionada.</h2></body></html>";
        }

        JLabel label = new JLabel(mensaje, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(label, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
}
