package modelo;

                                                                  
                               
   
final class Registro<T> {
    private Object[] datos = new Object[8];
    private int cantidad;

    void agregar(T elemento) {
        if (cantidad == datos.length) {
            Object[] ampliado = new Object[cantidad * 2];
            System.arraycopy(datos, 0, ampliado, 0, cantidad);
            datos = ampliado;
        }
        datos[cantidad++] = elemento;
    }

    int cantidad() { return cantidad; }

    @SuppressWarnings("unchecked")
    T obtener(int indice) {
        if (indice < 0 || indice >= cantidad) throw new IndexOutOfBoundsException(indice);
        return (T) datos[indice];
    }

    
    void retirarUltimo() { datos[--cantidad] = null; }
}
