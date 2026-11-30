package vista;
import javax.swing.table.AbstractTableModel;

                                                 
final class TablaLectura extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private final String[] columnas;
    private final String[][] filas;
    TablaLectura(String[] columnas, String[][] filas) {
        this.columnas = columnas;
        this.filas = filas;
    }
    @Override public int getRowCount() { return filas.length; }
    @Override public int getColumnCount() { return columnas.length; }
    @Override public String getColumnName(int i) { return columnas[i]; }
    @Override public Object getValueAt(int fila, int columna) { return filas[fila][columna]; }
}
