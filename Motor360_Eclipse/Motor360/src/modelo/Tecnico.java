package modelo;

/** Técnico identificado por documento. El despacho controla su ocupación. */
final class Tecnico {
    final String id, especialidad, sector;
    boolean ocupado;
    Tecnico(String id, String especialidad, String sector) {
        this.id = id;
        this.especialidad = especialidad;
        this.sector = sector;
    }
}
