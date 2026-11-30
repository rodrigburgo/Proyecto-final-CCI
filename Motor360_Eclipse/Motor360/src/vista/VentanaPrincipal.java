package vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.net.URL;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

                                                                                       
public final class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    
    private static final Color AZUL = new Color(0x0B2A5B);
    private static final Color AZUL_CLARO = new Color(0xF2F6FB);
    private static final Color AZUL_PESTANA = new Color(0xE4ECF7);
    private static final Color NARANJA = new Color(0xF97316);
    private static final Color NARANJA_CLARO = new Color(0xFFE3CC);
    private static final Color ROJO = new Color(0xC62828);
    private static final Color GRIS = new Color(0x5F6B7A);
    private static final Font FUENTE = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font FUENTE_NEGRITA = FUENTE.deriveFont(Font.BOLD);
    private static final String SEPARADOR = "&nbsp;&nbsp;&nbsp;<font color='#F97316'><b>|</b></font>&nbsp;&nbsp;&nbsp;";

    private final JTable tablaUnidades = new JTable();
    private final JTable tablaTecnicos = new JTable();
    private final JTable tablaSolicitudes = new JTable();
    private final JTable tablaCola = new JTable();
    private final JTable tablaMaletines = new JTable();
    private final JTable tablaRepuestos = new JTable();
    private final JTable tablaHistorial = new JTable();
    private final JButton registrarUnidad = new JButton("Registrar unidad");
    private final JButton mantenimiento = new JButton("Cambiar mantenimiento");
    private final JButton registrarTecnico = new JButton("Registrar técnico");
    private final JButton recibir = new JButton("Nueva solicitud");
    private final JButton reevaluar = new JButton("Reevaluar seleccionada");
    private final JButton solucionar = new JButton("Solucionar seleccionada");
    private final JButton exportar = new JButton("Exportar CSV del día");
    private final JButton despachar = new JButton("Despachar el primer caso");
    private final JButton auditar = new JButton("Auditar el maletín superior");
    private final JButton ingresarPieza = new JButton("Ingresar pieza");
    private final JButton sacarPieza = new JButton("Despachar pieza superior");
    private final JButton deshacer = new JButton("Deshacer última acción");
    private final JLabel resumen = new JLabel(" ");
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final JPanel barraPestanas = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    private final Pestana[] pestanas = new Pestana[7];
    private int totalPestanas;

                                                                                        
    public VentanaPrincipal() {
        setTitle("Asistencia Motor 360 · Centro de control");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(1100, 600));
        setLocationRelativeTo(null);
        ImageIcon icono = imagen("/recursos/icono.png", 64);
        if (icono != null) setIconImage(icono.getImage());

        getContentPane().setBackground(Color.WHITE);
        getContentPane().add(crearEncabezado(), BorderLayout.NORTH);
        getContentPane().add(crearCentro(), BorderLayout.CENTER);
        getContentPane().add(crearBarraEstado(), BorderLayout.SOUTH);

        for (JTable t : new JTable[]{tablaUnidades, tablaTecnicos, tablaSolicitudes, tablaCola,
                tablaMaletines, tablaRepuestos, tablaHistorial}) estilizar(t);

        estilizar(registrarUnidad, NARANJA, new Glifo(VentanaPrincipal::mas));
        estilizar(registrarTecnico, NARANJA, new Glifo(VentanaPrincipal::mas));
        estilizar(recibir, NARANJA, new Glifo(VentanaPrincipal::mas));
        estilizar(despachar, NARANJA, new Glifo(VentanaPrincipal::derecha));
        estilizar(mantenimiento, AZUL, new Glifo(VentanaPrincipal::actualizar));
        estilizar(reevaluar, AZUL, new Glifo(VentanaPrincipal::actualizar));
        estilizar(solucionar, AZUL, new Glifo(VentanaPrincipal::visto));
        estilizar(exportar, AZUL, new Glifo(VentanaPrincipal::abajo));
        estilizar(auditar, AZUL, new Glifo(VentanaPrincipal::lupa));
        estilizar(ingresarPieza, AZUL, new Glifo(VentanaPrincipal::mas));
        estilizar(sacarPieza, AZUL, new Glifo(VentanaPrincipal::arriba));
        estilizar(deshacer, GRIS, new Glifo(VentanaPrincipal::izquierda));

        agregarPestana("Unidades", tablaUnidades, registrarUnidad, mantenimiento);
        agregarPestana("Técnicos", tablaTecnicos, registrarTecnico);
        agregarPestana("Solicitudes", tablaSolicitudes, recibir, reevaluar, solucionar, exportar);
        agregarPestana("Cola", tablaCola, despachar);
        agregarPestana("Maletines", tablaMaletines, auditar);
        agregarPestana("Repuestos", tablaRepuestos, ingresarPieza, sacarPieza);
        agregarPestana("Historial", tablaHistorial, deshacer);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout(20, 0));
        encabezado.setBackground(Color.WHITE);
        encabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 5, 0, NARANJA), new EmptyBorder(8, 16, 8, 28)));
        ImageIcon logo = imagen("/recursos/logo.png", 112);
        JLabel marca = logo != null ? new JLabel(logo) : new JLabel("MOTOR 360");
        if (logo == null) {
            marca.setFont(FUENTE.deriveFont(Font.BOLD, 34f));
            marca.setForeground(AZUL);
        }
        encabezado.add(marca, BorderLayout.WEST);

        JPanel linea = new JPanel();
        linea.setBackground(AZUL);
        JPanel divisor = new JPanel(new BorderLayout());
        divisor.setOpaque(false);
        divisor.setBorder(new EmptyBorder(14, 0, 14, 0));
        divisor.setPreferredSize(new Dimension(2, 0));
        divisor.add(linea, BorderLayout.CENTER);

        JLabel titulo = new JLabel();
        titulo.setForeground(AZUL);
        titulo.setFont(FUENTE);

        JPanel derecha = new JPanel(new BorderLayout(22, 0));
        derecha.setOpaque(false);
        derecha.add(divisor, BorderLayout.WEST);
        derecha.add(titulo, BorderLayout.CENTER);
        encabezado.add(derecha, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Color.WHITE);
        barraPestanas.setOpaque(false);
        barraPestanas.setBorder(new EmptyBorder(10, 12, 0, 12));
        centro.add(barraPestanas, BorderLayout.NORTH);
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(BorderFactory.createLineBorder(AZUL, 2));
        JPanel marco = new JPanel(new BorderLayout());
        marco.setBackground(Color.WHITE);
        marco.setBorder(new EmptyBorder(0, 12, 8, 12));
        marco.add(contenido, BorderLayout.CENTER);
        centro.add(marco, BorderLayout.CENTER);
        return centro;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        barra.setBackground(AZUL);
        resumen.setForeground(Color.WHITE);
        resumen.setFont(FUENTE.deriveFont(14f));
        barra.add(resumen);
        return barra;
    }

    private void agregarPestana(String titulo, JTable tabla, JButton... botones) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.getViewport().setBackground(Color.WHITE);
        panel.add(desplazamiento, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        acciones.setBackground(Color.WHITE);
        for (JButton b : botones) acciones.add(b);
        panel.add(acciones, BorderLayout.SOUTH);
        contenido.add(panel, titulo);

        final int indice = totalPestanas;
        Pestana pestana = new Pestana(titulo);
        pestana.addActionListener(e -> seleccionar(indice));
        pestanas[totalPestanas++] = pestana;
        barraPestanas.add(pestana);
        if (indice == 0) seleccionar(0);
    }

    private void seleccionar(int indice) {
        for (int i = 0; i < totalPestanas; i++) pestanas[i].setSelected(i == indice);
        tarjetas.show(contenido, pestanas[indice].getText());
    }

    private static void estilizar(JButton boton, Color fondo, Glifo icono) {
        boton.setBackground(fondo);
        boton.setForeground(Color.WHITE);
        boton.setFont(FUENTE_NEGRITA.deriveFont(14f));
        boton.setIcon(icono);
        boton.setIconTextGap(10);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(9, 16, 9, 18));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void estilizar(JTable tabla) {
        tabla.setFont(FUENTE);
        tabla.setRowHeight(28);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xE3E8EF));
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(NARANJA_CLARO);
        tabla.setSelectionForeground(AZUL);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setDefaultRenderer(Object.class, new Celdas());
        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 36));
        cabecera.setDefaultRenderer(new Cabecera());
    }

                                                                                                    
    private static ImageIcon imagen(String ruta, int alto) {
        URL url = VentanaPrincipal.class.getResource(ruta);
        if (url == null) return null;
        ImageIcon original = new ImageIcon(url);
        int ancho = original.getIconWidth() * alto / original.getIconHeight();
        return new ImageIcon(original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
    }

                                                                                            
    private static final class Pestana extends JToggleButton {
        private static final long serialVersionUID = 1L;

        Pestana(String titulo) {
            super(titulo);
            setFont(FUENTE_NEGRITA.deriveFont(14f));
            setForeground(AZUL);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 22, 9, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? NARANJA_CLARO : AZUL_PESTANA);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() + 14, 16, 16);
            g2.setColor(AZUL);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() + 14, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

                                                                             
    private interface Dibujo {
        void pintar(Graphics2D g, int s);
    }

                                                                              
    private static final class Glifo implements Icon {
        private static final int LADO = 18;
        private final Dibujo dibujo;

        Glifo(Dibujo dibujo) { this.dibujo = dibujo; }

        @Override public int getIconWidth() { return LADO; }
        @Override public int getIconHeight() { return LADO; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            dibujo.pintar(g2, LADO);
            g2.dispose();
        }
    }

    private static void mas(Graphics2D g, int s) {
        g.draw(new Line2D.Double(s / 2.0, 3, s / 2.0, s - 3));
        g.draw(new Line2D.Double(3, s / 2.0, s - 3, s / 2.0));
    }

    private static void visto(Graphics2D g, int s) {
        g.draw(new Line2D.Double(3, 9, 7, 13));
        g.draw(new Line2D.Double(7, 13, 15, 5));
    }

    private static void lupa(Graphics2D g, int s) {
        g.draw(new Ellipse2D.Double(2, 2, 10, 10));
        g.draw(new Line2D.Double(10.5, 10.5, 16, 16));
    }

    private static void flecha(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
        double angulo = Math.atan2(y2 - y1, x2 - x1);
        for (int lado = -1; lado <= 1; lado += 2) {
            double a = angulo + Math.PI + lado * Math.toRadians(40);
            g.draw(new Line2D.Double(x2, y2, x2 + 6 * Math.cos(a), y2 + 6 * Math.sin(a)));
        }
    }

    private static void derecha(Graphics2D g, int s) { flecha(g, 3, s / 2.0, s - 3, s / 2.0); }
    private static void izquierda(Graphics2D g, int s) { flecha(g, s - 3, s / 2.0, 3, s / 2.0); }
    private static void arriba(Graphics2D g, int s) { flecha(g, s / 2.0, s - 3, s / 2.0, 3); }

    private static void abajo(Graphics2D g, int s) {
        flecha(g, s / 2.0, 2, s / 2.0, s - 6);
        g.draw(new Line2D.Double(3, s - 3, s - 3, s - 3));
    }

    private static void actualizar(Graphics2D g, int s) {
        double radio = (s - 6) / 2.0, centro = s / 2.0;
        g.draw(new Arc2D.Double(3, 3, s - 6, s - 6, 60, 270, Arc2D.OPEN));
        double fin = Math.toRadians(330);
        double px = centro + radio * Math.cos(fin), py = centro - radio * Math.sin(fin);
        double dx = -Math.sin(fin), dy = -Math.cos(fin);
        double punta_x = px + dx * 2, punta_y = py + dy * 2;
        for (int lado = -1; lado <= 1; lado += 2) {
            g.draw(new Line2D.Double(punta_x, punta_y,
                    punta_x - dx * 5 - lado * dy * 4, punta_y - dy * 5 + lado * dx * 4));
        }
    }

                                                                            
    private static final class Celdas extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            String texto = valor == null ? "" : valor.toString();
            boolean critica = texto.equals("Crítica") || texto.contains("|  Crítica  |");
            boolean prioritaria = texto.equals("Prioritaria") || texto.contains("|  Prioritaria  |");
            if (!seleccionada) {
                setBackground(fila % 2 == 0 ? Color.WHITE : AZUL_CLARO);
                setForeground(critica ? ROJO : prioritaria ? NARANJA.darker() : AZUL);
            }
            setFont(critica || prioritaria ? FUENTE_NEGRITA : FUENTE);
            return this;
        }
    }

                                                  
    private static final class Cabecera extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setBackground(AZUL);
            setForeground(Color.WHITE);
            setFont(FUENTE_NEGRITA.deriveFont(14f));
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

                                                     
    public JButton registrarUnidad() { return registrarUnidad; }
                                                          
    public JButton mantenimiento() { return mantenimiento; }
                                                       
    public JButton registrarTecnico() { return registrarTecnico; }
                                                    
    public JButton recibir() { return recibir; }
                                                           
    public JButton reevaluar() { return reevaluar; }
                                                            
    public JButton solucionar() { return solucionar; }
                                                          
    public JButton exportar() { return exportar; }
                                                             
    public JButton despachar() { return despachar; }
                                                                 
    public JButton auditar() { return auditar; }
                                                   
    public JButton ingresarPieza() { return ingresarPieza; }
                                                             
    public JButton sacarPieza() { return sacarPieza; }
                                                             
    public JButton deshacer() { return deshacer; }

                                                                                        
    public void mostrar(String[][] unidades, String[][] tecnicos, String[][] servicios,
                        String[] cola, String[] maletines, String[] piezas, String[] historial) {
        tablaUnidades.setModel(new TablaLectura(new String[]{"UUID", "Tipo", "Zona", "Estado", "Disponible"}, unidades));
        tablaTecnicos.setModel(new TablaLectura(new String[]{"Documento", "Especialidad", "Sector", "Estado"}, tecnicos));
        tablaSolicitudes.setModel(new TablaLectura(new String[]{"Turno", "Cliente", "Incidente", "Zona", "Prioridad", "Estado", "Unidad", "Técnico"}, servicios));
        tablaCola.setModel(new TablaLectura(new String[]{"Orden de despacho · turno, prioridad, incidente y zona"}, columna(cola)));
        tablaMaletines.setModel(new TablaLectura(new String[]{"Pendientes de auditoría · último recibido primero"}, columna(maletines)));
        tablaRepuestos.setModel(new TablaLectura(new String[]{"Existencias · última pieza primero"}, columna(piezas)));
        tablaHistorial.setModel(new TablaLectura(new String[]{"Transacciones · más reciente primero"}, columna(historial)));
        tablaUnidades.getColumnModel().getColumn(0).setPreferredWidth(300);
        resumen.setText("<html>Unidades: " + unidades.length + SEPARADOR + "Técnicos: " + tecnicos.length
                + SEPARADOR + "Solicitudes: " + servicios.length + SEPARADOR + "En cola: " + cola.length
                + SEPARADOR + "Maletines por auditar: " + maletines.length
                + SEPARADOR + "Repuestos: " + piezas.length + "</html>");
    }

    private String[][] columna(String[] datos) {
        String[][] filas = new String[datos.length][1];
        for (int i = 0; i < datos.length; i++) filas[i][0] = datos[i];
        return filas;
    }
    private String seleccionado(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Selecciona una fila primero.");
        return tabla.getValueAt(fila, 0).toString();
    }
                                                        
    public String unidadSeleccionada() { return seleccionado(tablaUnidades); }
                                                      
    public int turnoSeleccionado() { return Integer.parseInt(seleccionado(tablaSolicitudes)); }
}