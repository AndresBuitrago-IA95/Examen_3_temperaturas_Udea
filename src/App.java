import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new FrmTemperaturas().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}

