package modelo;
import java.time.LocalDateTime;

                                                                                           
final class Solicitud {
                                      
    enum Estado { PENDIENTE, EN_ATENCION, SOLUCIONADA }
    final int turno;
    final Cliente cliente;
    final String averia, zona;
    int riesgo, congestion, gravedad;
    Estado estado = Estado.PENDIENTE;
    Unidad unidad;
    Tecnico tecnico;
    LocalDateTime cierre;

    Solicitud(int turno, Cliente cliente, String averia, String zona) {
        this.turno = turno;
        this.cliente = cliente;
        this.averia = averia;
        this.zona = zona;
    }

    
    int nivel() {
        if ("Emergencia".equals(cliente.perfil()) || riesgo == 2 || gravedad == 2) return 2;
        if (riesgo + congestion + gravedad >= 2) return 1;
        return 0;
    }

    String prioridad() { return new String[]{"Ordinaria", "Prioritaria", "Crítica"}[nivel()]; }
}
