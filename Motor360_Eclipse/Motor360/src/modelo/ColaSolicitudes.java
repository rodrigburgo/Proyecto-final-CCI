package modelo;

                                                                           
                                                
   
final class ColaSolicitudes {
                                         
    private static final class Nodo {
        final Solicitud solicitud;
        Nodo siguiente;
        Nodo(Solicitud solicitud) { this.solicitud = solicitud; }
    }
    private Nodo frente;

    Solicitud primera() {
        if (frente == null) throw new IllegalStateException("No hay solicitudes pendientes.");
        return frente.solicitud;
    }

    void insertar(Solicitud solicitud) {
        Nodo anterior = null, actual = frente;
        while (actual != null && precede(actual.solicitud, solicitud)) {
            anterior = actual;
            actual = actual.siguiente;
        }
        Nodo nuevo = new Nodo(solicitud);
        nuevo.siguiente = actual;
        if (anterior == null) frente = nuevo;
        else anterior.siguiente = nuevo;
    }

    private boolean precede(Solicitud a, Solicitud b) {
        return a.nivel() > b.nivel() || (a.nivel() == b.nivel() && a.turno < b.turno);
    }

    void retirar(Solicitud solicitud) {
        Nodo anterior = null, actual = frente;
        while (actual != null && actual.solicitud != solicitud) {
            anterior = actual;
            actual = actual.siguiente;
        }
        if (actual == null) throw new IllegalStateException("El caso ya salió de la cola.");
        if (anterior == null) frente = actual.siguiente;
        else anterior.siguiente = actual.siguiente;
    }

    String[] filas() {
        Registro<String> filas = new Registro<>();
        for (Nodo n = frente; n != null; n = n.siguiente) {
            Solicitud s = n.solicitud;
            filas.agregar("#" + s.turno + "  |  " + s.prioridad() + "  |  " + s.averia + "  |  " + s.zona);
        }
        String[] salida = new String[filas.cantidad()];
        for (int i = 0; i < salida.length; i++) salida[i] = filas.obtener(i);
        return salida;
    }
}
