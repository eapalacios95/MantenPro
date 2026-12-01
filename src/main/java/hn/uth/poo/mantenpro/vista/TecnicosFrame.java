package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.TecnicoControlador;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/** CRUD de técnicos. */
public class TecnicosFrame extends MarcoInterno {

    private final TecnicoControlador controlador = new TecnicoControlador();
    private final ModeloTabla<Tecnico> modelo = new ModeloTabla<Tecnico>()
            .columna("Código", Tecnico::getCodigo)
            .columna("Nombre", Tecnico::getNombre)
            .columna("Teléfono", Tecnico::getTelefono);
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtCodigo = new JTextField(10);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtTelefono = new JTextField(10);
    private boolean esNuevo = true;

    public TecnicosFrame() {
        super("Técnicos", 640, 420);
        UtilVista.configurarTabla(tabla);
        txtCodigo.setToolTipText("Formato TEC-001");
        txtTelefono.setToolTipText("8 dígitos, ej. 9876-5432");

        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnEliminar = new JButton("Eliminar");
        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnEliminar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(UtilVista.formulario("Datos del técnico",
                "Código", txtCodigo, "Nombre", txtNombre, "Teléfono", txtTelefono), BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
    }

    @Override
    public void refrescar() {
        modelo.setFilas(controlador.listar());
    }

    private void mostrarSeleccion() {
        Tecnico t = modelo.getFila(tabla.getSelectedRow());
        if (t == null) return;
        esNuevo = false;
        txtCodigo.setText(t.getCodigo());
        txtCodigo.setEnabled(false);
        txtNombre.setText(t.getNombre());
        txtTelefono.setText(t.getTelefono());
    }

    private void limpiar() {
        esNuevo = true;
        tabla.clearSelection();
        txtCodigo.setEnabled(true);
        txtCodigo.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCodigo.requestFocus();
    }

    private void guardar() {
        boolean ok = ejecutar(() -> {
            Tecnico t = controlador.guardar(esNuevo, txtCodigo.getText(), txtNombre.getText(), txtTelefono.getText());
            refrescar();
            Mensajes.info(this, "Técnico " + t.getCodigo() + " guardado.");
        });
        if (ok) limpiar();
    }

    private void eliminar() {
        Tecnico t = modelo.getFila(tabla.getSelectedRow());
        if (t == null) {
            Mensajes.advertencia(this, "Seleccione un técnico de la tabla.");
            return;
        }
        if (!Mensajes.confirmar(this, "¿Eliminar al técnico " + t + "?")) return;
        if (ejecutar(() -> controlador.eliminar(t.getCodigo()))) {
            refrescar();
            limpiar();
        }
    }
}
