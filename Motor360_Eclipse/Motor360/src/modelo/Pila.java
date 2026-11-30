package modelo;

                                                                  
                             
   
final class Pila<T> {
                                                
    private record Nodo<T>(T valor, Nodo<T> siguiente) {}
    private Nodo<T> tope;

    void apilar(T valor) { tope = new Nodo<>(valor, tope); }

    T retirar() {
        if (tope == null) throw new IllegalStateException("La pila está vacía.");
        T valor = tope.valor();
        tope = tope.siguiente();
        return valor;
    }

    String[] listar() {
        int cantidad = 0;
        for (var n = tope; n != null; n = n.siguiente()) cantidad++;
        String[] filas = new String[cantidad];
        int i = 0;
        for (var n = tope; n != null; n = n.siguiente()) filas[i++] = n.valor().toString();
        return filas;
    }
}
