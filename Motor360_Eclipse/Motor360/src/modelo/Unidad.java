package modelo;
import java.util.UUID;

/** Unidad móvil. La disponibilidad se deduce de su único estado. */
final class Unidad {
    /** Estados mutuamente excluyentes de la flota. */
    enum Estado { DISPONIBLE, ASIGNADA, MANTENIMIENTO }
    final String id = UUID.randomUUID().toString();
    final String tipo, zona;
    Estado estado = Estado.DISPONIBLE;

    Unidad(String tipo, String zona) {
        this.tipo = tipo;
        this.zona = zona;
    }
}
