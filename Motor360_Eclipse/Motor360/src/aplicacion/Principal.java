package aplicacion;
import controlador.ControladorCentral;
import modelo.Central;
import vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

/** Punto de entrada de la aplicación de escritorio Motor360. */
public final class Principal {
    private Principal() {}
    /** Inicializa MVC en el hilo de eventos de Swing.
     * @param args argumentos de arranque
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            new ControladorCentral(new Central(), ventana);
            ventana.setVisible(true);
        });
    }
}
