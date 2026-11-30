package aplicacion;
import controlador.ControladorCentral;
import modelo.Central;
import vista.VentanaPrincipal;
import javax.swing.SwingUtilities;

                                                                 
public final class Principal {
    private Principal() {}
                                                      
                                         
       
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            new ControladorCentral(new Central(), ventana);
            ventana.setVisible(true);
        });
    }
}
