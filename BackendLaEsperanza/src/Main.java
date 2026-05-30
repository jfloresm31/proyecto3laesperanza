
import progra3_jflores.vistas.VentanaPrincipal;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Le damos un aspecto visual más moderno al sistema nativo de Windows
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("No se pudo establecer el diseño del sistema.");
        }

        // Ejecutamos e iniciamos la interfaz gráfica 100% funcional
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentanaPrincipal().setVisible(true);
            }
        });
    }
}