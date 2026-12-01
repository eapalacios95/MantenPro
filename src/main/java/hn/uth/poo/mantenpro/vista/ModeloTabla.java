package hn.uth.poo.mantenpro.vista;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/**
 * Modelo de JTable genérico: cada columna se define con un nombre y una lambda
 * que extrae el valor del objeto. Ejemplo:
 * new ModeloTabla&lt;Tecnico&gt;().columna("Código", Tecnico::getCodigo)
 */
public class ModeloTabla<T> extends AbstractTableModel {

    private final List<String> nombres = new ArrayList<>();
    private final List<Function<T, Object>> extractores = new ArrayList<>();
    private List<T> filas = new ArrayList<>();

    public ModeloTabla<T> columna(String nombre, Function<T, Object> extractor) {
        nombres.add(nombre);
        extractores.add(extractor);
        return this;
    }

    public void setFilas(List<T> filas) {
        this.filas = new ArrayList<>(filas);
        fireTableDataChanged();
    }

    public List<T> getFilas() {
        return Collections.unmodifiableList(filas);
    }

    public T getFila(int indice) {
        return indice >= 0 && indice < filas.size() ? filas.get(indice) : null;
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return nombres.size();
    }

    @Override
    public String getColumnName(int columna) {
        return nombres.get(columna);
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        return extractores.get(columna).apply(filas.get(fila));
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
}
