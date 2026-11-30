package modelo;

                                                                               
final class Tecnico {
    final String id, especialidad, sector;
    boolean ocupado;
    Tecnico(String id, String especialidad, String sector) {
        this.id = id;
        this.especialidad = especialidad;
        this.sector = sector;
    }
}
