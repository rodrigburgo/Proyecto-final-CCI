package modelo;
import java.util.UUID;

                                                                      
final class Unidad {
                                                      
    enum Estado { DISPONIBLE, ASIGNADA, MANTENIMIENTO }
    final String id = UUID.randomUUID().toString();
    final String tipo, zona;
    Estado estado = Estado.DISPONIBLE;

    Unidad(String tipo, String zona) {
        this.tipo = tipo;
        this.zona = zona;
    }
}
