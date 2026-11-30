package vista;

import javax.swing.*;
import java.awt.Component;
import java.awt.GridLayout;
import java.nio.file.Path;

                                                                                        
public final class Formulario {
    private final JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

                                                  
    public JTextField texto(String etiqueta) {
        JTextField campo = new JTextField(22);
        panel.add(new JLabel(etiqueta));
        panel.add(campo);
        return campo;
    }

                                                              
    public JComboBox<String> opcion(String etiqueta, String... opciones) {
        JComboBox<String> campo = new JComboBox<>(opciones);
        panel.add(new JLabel(etiqueta));
        panel.add(campo);
        return campo;
    }

                                                                       
    public boolean aceptar(Component padre, String titulo) {
        return JOptionPane.showConfirmDialog(padre, panel, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

                                                                                                
    public static Path destino(Component padre) {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File("Motor360-" + java.time.LocalDate.now() + ".csv"));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) return null;
        var archivo = selector.getSelectedFile();
        if (archivo.exists() && JOptionPane.showConfirmDialog(padre, "¿Reemplazar el archivo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return null;
        return archivo.toPath();
    }
}
