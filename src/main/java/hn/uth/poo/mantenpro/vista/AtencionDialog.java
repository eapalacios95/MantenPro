package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.excepciones.MantenProException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Diálogo para registrar una atención (parcial o final). Si los datos son inválidos
 * muestra el mensaje y se queda abierto para corregirlos.
 */
public class AtencionDialog extends JDialog {

    /** Acción que se ejecuta al pulsar Guardar. */
    public interface Accion {
        void guardar(String detalle, String horas, String repuestos);
    }

    private final JTextArea txtDetalle = new JTextArea(5, 32);
    private final JTextField txtHoras = new JTextField("1", 6);
    private final JTextField txtRepuestos = new JTextField(24);
    private boolean guardado;

    private AtencionDialog(Window padre, String titulo, String encabezado, Accion accion) {
        super(padre, titulo, ModalityType.APPLICATION_MODAL);
        txtDetalle.setLineWrap(true);
        txtDetalle.setWrapStyleWord(true);

        JPanel form = UtilVista.formulario("Atención", "Horas trabajadas", txtHoras, "Repuestos", txtRepuestos);
        JPanel centro = new JPanel(new BorderLayout(4, 4));
        centro.add(new JLabel("<html><b>" + encabezado + "</b><br>Detalle del trabajo realizado (mínimo 5 caracteres):</html>"),
                BorderLayout.NORTH);
        centro.add(new JScrollPane(txtDetalle), BorderLayout.CENTER);
        centro.add(form, BorderLayout.SOUTH);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> {
            try {
                accion.guardar(txtDetalle.getText(), txtHoras.getText(), txtRepuestos.getText());
                guardado = true;
                dispose();
            } catch (MantenProException ex) {
                Mensajes.advertencia(this, ex.getMessage());
            }
        });
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnGuardar);
        botones.add(btnCancelar);

        JPanel raiz = new JPanel(new BorderLayout(6, 6));
        raiz.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
        pack();
        setLocationRelativeTo(padre);
    }

    /** @return true si se guardó correctamente */
    public static boolean mostrar(Component padre, String titulo, String encabezado, Accion accion) {
        AtencionDialog d = new AtencionDialog(SwingUtilities.getWindowAncestor(padre), titulo, encabezado, accion);
        d.setVisible(true);
        return d.guardado;
    }
}
