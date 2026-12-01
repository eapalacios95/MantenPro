package hn.uth.poo.mantenpro.vista;

import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * Elemento genérico de un JComboBox: texto a mostrar + valor real.
 * Sirve para filtros con la opción "Todos" (valor null).
 */
public final class Opcion<T> {

    private final String etiqueta;
    private final T valor;

    public Opcion(String etiqueta, T valor) {
        this.etiqueta = etiqueta;
        this.valor = valor;
    }

    public T getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    /** Llena un combo con "Todos" + cada valor de la lista, conservando la selección si es posible. */
    public static <T> void llenarConTodos(JComboBox<Opcion<T>> combo, String textoTodos, List<T> valores) {
        T seleccionado = valorDe(combo);
        List<Opcion<T>> opciones = new ArrayList<>();
        opciones.add(new Opcion<>(textoTodos, null));
        int indice = 0;
        for (T v : valores) {
            opciones.add(new Opcion<>(v.toString(), v));
            if (v.equals(seleccionado)) {
                indice = opciones.size() - 1;
            }
        }
        @SuppressWarnings("unchecked")
        Opcion<T>[] arreglo = opciones.toArray(new Opcion[0]);
        combo.setModel(new DefaultComboBoxModel<>(arreglo));
        combo.setSelectedIndex(indice);
    }

    public static <T> T valorDe(JComboBox<Opcion<T>> combo) {
        Object sel = combo.getSelectedItem();
        return sel == null ? null : combo.getItemAt(combo.getSelectedIndex()).getValor();
    }
}
