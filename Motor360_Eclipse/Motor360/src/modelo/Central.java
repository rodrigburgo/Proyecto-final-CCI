package modelo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

                                                                                   
                                                     
public final class Central {
    private final Registro<Unidad> unidades = new Registro<>();
    private final Registro<Tecnico> tecnicos = new Registro<>();
    private final Registro<Solicitud> solicitudes = new Registro<>();
    private final ColaSolicitudes pendientes = new ColaSolicitudes();
    private final Pila<String> maletines = new Pila<>();
    private final Pila<String> repuestos = new Pila<>();
    private final Pila<Cambio> historial = new Pila<>();
    private int siguienteTurno = 1;

                                                                             
    private record Cambio(String descripcion, Runnable inversa) {
        @Override public String toString() { return descripcion; }
    }

    private void guardar(String descripcion, Runnable inversa) {
        historial.apilar(new Cambio(descripcion, inversa));
    }

    private static String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Falta " + campo + ".");
        return valor.strip();
    }

                                                         
    public String registrarUnidad(String tipo, String zona) {
        Unidad u = new Unidad(obligatorio(tipo, "tipo"), obligatorio(zona, "zona"));
        unidades.agregar(u);
        guardar("Alta de unidad " + u.id, unidades::retirarUltimo);
        return u.id;
    }

                                                                     
    public void registrarTecnico(String documento, String especialidad, String sector) {
        String id = obligatorio(documento, "identificación");
        for (int i = 0; i < tecnicos.cantidad(); i++)
            if (tecnicos.obtener(i).id.equals(id)) throw new IllegalArgumentException("El técnico ya existe.");
        tecnicos.agregar(new Tecnico(id, obligatorio(especialidad, "especialidad"), obligatorio(sector, "sector")));
        guardar("Alta de técnico " + id, tecnicos::retirarUltimo);
    }

    private Unidad unidad(String id) {
        for (int i = 0; i < unidades.cantidad(); i++)
            if (unidades.obtener(i).id.equals(id)) return unidades.obtener(i);
        throw new IllegalArgumentException("Unidad desconocida.");
    }

    private Tecnico tecnico(String id) {
        for (int i = 0; i < tecnicos.cantidad(); i++)
            if (tecnicos.obtener(i).id.equals(id)) return tecnicos.obtener(i);
        throw new IllegalArgumentException("Técnico desconocido.");
    }

    private Solicitud solicitud(int turno) {
        for (int i = 0; i < solicitudes.cantidad(); i++)
            if (solicitudes.obtener(i).turno == turno) return solicitudes.obtener(i);
        throw new IllegalArgumentException("Solicitud desconocida.");
    }

                                                                                            
    public void cambiarMantenimiento(String id) {
        Unidad u = unidad(id);
        Unidad.Estado anterior = u.estado;
        if (anterior == Unidad.Estado.ASIGNADA) throw new IllegalStateException("La unidad tiene un servicio activo.");
        u.estado = anterior == Unidad.Estado.DISPONIBLE ? Unidad.Estado.MANTENIMIENTO : Unidad.Estado.DISPONIBLE;
        guardar("Unidad " + id + " pasa a " + u.estado, () -> u.estado = anterior);
    }

    private static void validarFactores(int riesgo, int congestion, int gravedad) {
        for (int valor : new int[]{riesgo, congestion, gravedad})
            if (valor < 0 || valor > 2) throw new IllegalArgumentException("Los factores deben estar entre 0 y 2.");
    }

                                                                                     
    public int recibir(String documento, String nombre, String perfil, String averia, String zona,
                       int riesgo, int congestion, int gravedad) {
        validarFactores(riesgo, congestion, gravedad);
        Cliente c = new Cliente(obligatorio(documento, "documento"), obligatorio(nombre, "nombre"), obligatorio(perfil, "perfil"));
        Solicitud s = new Solicitud(siguienteTurno, c, obligatorio(averia, "avería"), obligatorio(zona, "zona"));
        s.riesgo = riesgo;
        s.congestion = congestion;
        s.gravedad = gravedad;
        siguienteTurno++;
        solicitudes.agregar(s);
        pendientes.insertar(s);
        guardar("Recepción #" + s.turno, () -> {
            pendientes.retirar(s);
            solicitudes.retirarUltimo();
        });
        return s.turno;
    }

                                                                                          
    public void reevaluar(int turno, int riesgo, int congestion, int gravedad) {
        Solicitud s = solicitud(turno);
        if (s.estado != Solicitud.Estado.PENDIENTE) throw new IllegalStateException("Solo se reevalúan pendientes.");
        validarFactores(riesgo, congestion, gravedad);
        int r = s.riesgo, c = s.congestion, g = s.gravedad;
        reordenar(s, riesgo, congestion, gravedad);
        guardar("Reevaluación #" + turno, () -> reordenar(s, r, c, g));
    }

    private void reordenar(Solicitud s, int riesgo, int congestion, int gravedad) {
        pendientes.retirar(s);
        s.riesgo = riesgo;
        s.congestion = congestion;
        s.gravedad = gravedad;
        pendientes.insertar(s);
    }

                                                                                 
    public void despachar(String idUnidad, String idTecnico) {
        Solicitud s = pendientes.primera();
        Unidad u = unidad(idUnidad);
        Tecnico t = tecnico(idTecnico);
        if (u.estado != Unidad.Estado.DISPONIBLE) throw new IllegalStateException("La unidad está asignada o en mantenimiento.");
        if (t.ocupado) throw new IllegalStateException("El técnico ya tiene un servicio activo.");
        pendientes.retirar(s);
        u.estado = Unidad.Estado.ASIGNADA;
        t.ocupado = true;
        s.unidad = u;
        s.tecnico = t;
        s.estado = Solicitud.Estado.EN_ATENCION;
        guardar("Despacho #" + s.turno, () -> {
            u.estado = Unidad.Estado.DISPONIBLE;
            t.ocupado = false;
            s.unidad = null;
            s.tecnico = null;
            s.estado = Solicitud.Estado.PENDIENTE;
            pendientes.insertar(s);
        });
    }

                                                                                              
    public void solucionar(int turno, String maletin) {
        Solicitud s = solicitud(turno);
        if (s.estado != Solicitud.Estado.EN_ATENCION) throw new IllegalStateException("Se requiere un servicio activo.");
        String etiqueta = obligatorio(maletin, "identificación del maletín") + " (servicio #" + turno + ")";
        s.estado = Solicitud.Estado.SOLUCIONADA;
        s.cierre = LocalDateTime.now();
        s.unidad.estado = Unidad.Estado.DISPONIBLE;
        s.tecnico.ocupado = false;
        maletines.apilar(etiqueta);
        guardar("Solución #" + turno, () -> {
            maletines.retirar();
            s.estado = Solicitud.Estado.EN_ATENCION;
            s.cierre = null;
            s.unidad.estado = Unidad.Estado.ASIGNADA;
            s.tecnico.ocupado = true;
        });
    }

                                                               
    public void auditar(String resultado) {
        String nota = obligatorio(resultado, "resultado de la revisión");
        String m = maletines.retirar();
        guardar("Maletín revisado: " + m + " · " + nota, () -> maletines.apilar(m));
    }

                                                    
    public void ingresarRepuesto(String nombre) {
        String pieza = obligatorio(nombre, "repuesto");
        repuestos.apilar(pieza);
        guardar("Ingreso de pieza: " + pieza, repuestos::retirar);
    }

                                                                                 
    public void despacharRepuesto() {
        String pieza = repuestos.retirar();
        guardar("Despacho de pieza: " + pieza, () -> repuestos.apilar(pieza));
    }

                                                  
    public void deshacer() { historial.retirar().inversa().run(); }

                                                                
    public String[] pendientes() { return pendientes.filas(); }
                                                            
    public String[] historial() { return historial.listar(); }
                                                                   
    public String[] maletines() { return maletines.listar(); }
                                                                     
    public String[] repuestos() { return repuestos.listar(); }

                                                                        
    public String[][] unidades() {
        String[][] filas = new String[unidades.cantidad()][];
        for (int i = 0; i < filas.length; i++) {
            Unidad u = unidades.obtener(i);
            filas[i] = new String[]{u.id, u.tipo, u.zona, u.estado.name(), u.estado == Unidad.Estado.DISPONIBLE ? "Sí" : "No"};
        }
        return filas;
    }

                                                     
    public String[][] tecnicos() {
        String[][] filas = new String[tecnicos.cantidad()][];
        for (int i = 0; i < filas.length; i++) {
            Tecnico t = tecnicos.obtener(i);
            filas[i] = new String[]{t.id, t.especialidad, t.sector, t.ocupado ? "En atención" : "Libre"};
        }
        return filas;
    }

                                                                          
    public String[][] servicios() {
        String[][] filas = new String[solicitudes.cantidad()][];
        for (int i = 0; i < filas.length; i++) {
            Solicitud s = solicitudes.obtener(i);
            filas[i] = new String[]{String.valueOf(s.turno), s.cliente.nombre(), s.averia, s.zona, s.prioridad(),
                    s.estado.name(), s.unidad == null ? "" : s.unidad.id, s.tecnico == null ? "" : s.tecnico.id};
        }
        return filas;
    }

                                                                                                  
    public void exportar(Path archivo, LocalDate dia) throws IOException {
        try (var salida = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            salida.write("Turno,Documento,Cliente,Perfil,Avería,Zona,Prioridad,Unidad,Técnico,Cierre");
            salida.newLine();
            for (int i = 0; i < solicitudes.cantidad(); i++) {
                Solicitud s = solicitudes.obtener(i);
                if (s.cierre == null || !dia.equals(s.cierre.toLocalDate())) continue;
                String[] campos = {String.valueOf(s.turno), s.cliente.documento(), s.cliente.nombre(),
                        s.cliente.perfil(), s.averia, s.zona, s.prioridad(), s.unidad.id, s.tecnico.id, s.cierre.toString()};
                for (int j = 0; j < campos.length; j++) {
                    if (j > 0) salida.write(',');
                    salida.write('"' + campos[j].replace("\"", "\"\"") + '"');
                }
                salida.newLine();
            }
        }
    }
}
