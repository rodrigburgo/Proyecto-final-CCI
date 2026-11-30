package controlador;

import modelo.Central;
import vista.Formulario;
import vista.VentanaPrincipal;
import javax.swing.*;
import java.io.IOException;
import java.time.LocalDate;

                                                                                                 
public final class ControladorCentral {
    private final Central modelo;
    private final VentanaPrincipal vista;

                                                                             
    public ControladorCentral(Central modelo, VentanaPrincipal vista) {
        this.modelo = modelo;
        this.vista = vista;
        enlazar(vista.registrarUnidad(), this::registrarUnidad);
        enlazar(vista.registrarTecnico(), this::registrarTecnico);
        enlazar(vista.mantenimiento(), () -> modelo.cambiarMantenimiento(vista.unidadSeleccionada()));
        enlazar(vista.recibir(), this::recibir);
        enlazar(vista.reevaluar(), this::reevaluar);
        enlazar(vista.despachar(), this::despachar);
        enlazar(vista.solucionar(), this::solucionar);
        enlazar(vista.auditar(), this::auditar);
        enlazar(vista.ingresarPieza(), this::ingresarPieza);
        enlazar(vista.sacarPieza(), modelo::despacharRepuesto);
        enlazar(vista.deshacer(), modelo::deshacer);
        enlazar(vista.exportar(), this::exportar);
        actualizar();
    }

    private void enlazar(JButton boton, Runnable accion) {
        boton.addActionListener(evento -> {
            try {
                accion.run();
                actualizar();
            } catch (IllegalArgumentException | IllegalStateException error) {
                JOptionPane.showMessageDialog(vista, error.getMessage(), "Operación pendiente", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void actualizar() {
        vista.mostrar(modelo.unidades(), modelo.tecnicos(), modelo.servicios(), modelo.pendientes(),
                modelo.maletines(), modelo.repuestos(), modelo.historial());
    }

    private String valor(JComboBox<String> campo) { return campo.getItemAt(campo.getSelectedIndex()); }

    private void registrarUnidad() {
        Formulario f = new Formulario();
        var tipo = f.opcion("Tipo", "Grúa", "Motocicleta", "Utilitario", "Coche ligero");
        var zona = f.texto("Zona de operación");
        if (f.aceptar(vista, "Registrar unidad")) modelo.registrarUnidad(valor(tipo), zona.getText());
    }

    private void registrarTecnico() {
        Formulario f = new Formulario();
        var documento = f.texto("Identificación");
        var especialidad = f.texto("Especialidad");
        var sector = f.texto("Sector de patrullaje");
        if (f.aceptar(vista, "Registrar técnico"))
            modelo.registrarTecnico(documento.getText(), especialidad.getText(), sector.getText());
    }

    private JComboBox<String> factor(Formulario f, String nombre) {
        return f.opcion(nombre, "0 · Bajo", "1 · Medio", "2 · Alto");
    }

    private void recibir() {
        Formulario f = new Formulario();
        var documento = f.texto("Documento del cliente");
        var nombre = f.texto("Nombre del cliente");
        var perfil = f.opcion("Perfil", "Particular", "Flota", "Aseguradora", "Emergencia");
        var averia = f.texto("Incidente");
        var zona = f.texto("Ubicación");
        var riesgo = factor(f, "Riesgo");
        var congestion = factor(f, "Congestión");
        var gravedad = factor(f, "Gravedad");
        if (f.aceptar(vista, "Recibir solicitud"))
            modelo.recibir(documento.getText(), nombre.getText(), valor(perfil), averia.getText(),
                    zona.getText(), riesgo.getSelectedIndex(), congestion.getSelectedIndex(), gravedad.getSelectedIndex());
    }

    private void reevaluar() {
        int turno = vista.turnoSeleccionado();
        Formulario f = new Formulario();
        var riesgo = factor(f, "Nuevo riesgo");
        var congestion = factor(f, "Nueva congestión");
        var gravedad = factor(f, "Nueva gravedad");
        if (f.aceptar(vista, "Reevaluar los tres factores · caso #" + turno))
            modelo.reevaluar(turno, riesgo.getSelectedIndex(), congestion.getSelectedIndex(), gravedad.getSelectedIndex());
    }

    private void despachar() {
        String[] cola = modelo.pendientes();
        if (cola.length == 0) throw new IllegalStateException("No hay solicitudes pendientes.");
        String[][] unidades = modelo.unidades(), tecnicos = modelo.tecnicos();
        Formulario f = new Formulario();
        var u = f.opcion("Unidad disponible");
        for (String[] fila : unidades)
            if (fila[4].equals("Sí")) u.addItem(fila[0] + " · " + fila[1] + " · " + fila[2]);
        var t = f.opcion("Técnico libre");
        String[] documentos = new String[tecnicos.length];
        int libres = 0;
        for (String[] fila : tecnicos) {
            if (fila[3].equals("Libre")) {
                documentos[libres++] = fila[0];
                t.addItem(fila[0] + " · " + fila[1] + " · " + fila[2]);
            }
        }
        if (u.getItemCount() == 0 || libres == 0)
            throw new IllegalStateException("Se requiere una unidad disponible y un técnico libre.");
        if (f.aceptar(vista, "Despachar " + cola[0]))
            modelo.despachar(valor(u).split(" · ", 2)[0], documentos[t.getSelectedIndex()]);
    }

    private void solucionar() {
        int turno = vista.turnoSeleccionado();
        Formulario f = new Formulario();
        var maletin = f.texto("Identificación del maletín utilizado");
        if (f.aceptar(vista, "Solucionar caso #" + turno)) modelo.solucionar(turno, maletin.getText());
    }

    private void auditar() {
        String[] pendientes = modelo.maletines();
        if (pendientes.length == 0) throw new IllegalStateException("No hay maletines pendientes.");
        Formulario f = new Formulario();
        var resultado = f.texto("Contenido verificado / piezas reemplazadas");
        if (f.aceptar(vista, "Auditar " + pendientes[0])) modelo.auditar(resultado.getText());
    }

    private void ingresarPieza() {
        Formulario f = new Formulario();
        var nombre = f.texto("Nombre o referencia");
        if (f.aceptar(vista, "Ingresar repuesto")) modelo.ingresarRepuesto(nombre.getText());
    }

    private void exportar() {
        var archivo = Formulario.destino(vista);
        if (archivo == null) return;
        try {
            modelo.exportar(archivo, LocalDate.now());
            JOptionPane.showMessageDialog(vista, "Reporte guardado en " + archivo);
        } catch (IOException error) {
            JOptionPane.showMessageDialog(vista, error.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
