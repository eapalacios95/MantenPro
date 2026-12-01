package hn.uth.poo.mantenpro.vista;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/** Utilidades de diseño compartidas por las ventanas. */
public final class UtilVista {

    public static final Color AZUL = new Color(0, 84, 147);
    public static final Color ROJO = new Color(190, 30, 45);
    public static final Color VERDE = new Color(0, 128, 64);

    private UtilVista() {
    }

    public static String lps(double valor) {
        return String.format(Locale.US, "Lps. %,.2f", valor);
    }

    /** Crea un panel de formulario de dos columnas por fila: etiqueta | campo. */
    public static JPanel formulario(String titulo, Object... etiquetasYCampos) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.anchor = GridBagConstraints.WEST;
        int columnasPorFila = 2; // pares etiqueta/campo por fila
        for (int i = 0; i < etiquetasYCampos.length; i += 2) {
            int par = (i / 2);
            c.gridy = par / columnasPorFila;
            c.gridx = (par % columnasPorFila) * 2;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            String etiqueta = String.valueOf(etiquetasYCampos[i]);
            panel.add(new JLabel(etiqueta.isEmpty() ? "" : etiqueta + ":"), c);
            c.gridx++;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add((JComponent) etiquetasYCampos[i + 1], c);
        }
        return panel;
    }

    public static void configurarTabla(JTable tabla) {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(false);
        tabla.setRowHeight(22);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
    }

    /** Llena un combo con objetos del modelo conservando la selección actual. */
    public static <T> void llenarCombo(JComboBox<T> combo, List<T> valores) {
        Object anterior = combo.getSelectedItem();
        @SuppressWarnings("unchecked")
        T[] arreglo = (T[]) valores.toArray();
        combo.setModel(new DefaultComboBoxModel<>(arreglo));
        if (anterior != null && valores.contains(anterior)) {
            combo.setSelectedItem(anterior);
        } else if (!valores.isEmpty()) {
            combo.setSelectedIndex(0);
        }
    }
}
