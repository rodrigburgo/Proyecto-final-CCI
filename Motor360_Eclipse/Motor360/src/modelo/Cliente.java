package modelo;

/** Datos obligatorios del solicitante asociados al incidente.
 * @param documento identificación del cliente
 * @param nombre nombre del cliente
 * @param perfil particular, flota, aseguradora o emergencia
 */
record Cliente(String documento, String nombre, String perfil) {}
