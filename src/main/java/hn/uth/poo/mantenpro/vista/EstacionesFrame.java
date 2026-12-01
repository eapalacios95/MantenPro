package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.EstacionControlador;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/** CRUD de estaciones con su dirección y técnico responsable. */
public class EstacionesFrame extends MarcoInterno {

    private final EstacionControlador controlador = new EstacionControlador();
    private final ModeloTabla<Estacion> modelo = new ModeloTabla<Estacion>()
            .columna("Código", Estacion::getCodigo)
            .columna("Nombre", Estacion::getNombre)
            .columna("Ciudad", e -> e.getDireccion().getCiudad())
            .columna("Colonia", e -> e.getDireccion().getColonia())
            .columna("Latitud", Estacion::getLatitud)
            .columna("Longitud", Estacion::getLongitud)
            .columna("Responsable", e -> e.getTecnico().getNombre())
            .columna("Equipos", e -> e.getEquipos().size());
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtCodigo = new JTextField(8);
    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtLatitud = new JTextField(8);
    private final JTextField txtLongitud = new JTextField(8);
    private final JTextField txtCiudad = new JTextField(14);
    private final JTextField txtColonia = new JTextField(14);
    private final JTextField txtReferencia = new JTextField(18);
    private final JComboBox<Tecnico> cboTecnico = new JComboBox<>();
    private boolean esNuevo = true;

    public EstacionesFrame() {
        super("Estaciones", 860, 500);
        UtilVista.configurarTabla(tabla);
        txtCodigo.setToolTipText("Formato EST-01");
        txtLatitud.setToolTipText("Entre 12.9 y 17.5 (ej. 15.5042)");
        txtLongitud.setToolTipText("Entre -89.4 y -83.1 (ej. -88.0250)");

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
        norte.add(UtilVista.formulario("Datos de la estación",
                "Código", txtCodigo, "Nombre", txtNombre,
                "Latitud", txtLatitud, "Longitud", txtLongitud,
                "Ciudad", txtCiudad, "Colonia", txtColonia,
                "Referencia", txtReferencia, "Técnico responsable", cboTecnico), BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarSeleccion();
        });
    }

    @Override
    public void refrescar() {
        UtilVista.llenarCombo(cboTecnico, controlador.tecnicos());
        modelo.setFilas(controlador.listar());
    }

    private void mostrarSeleccion() {
        Estacion e = modelo.getFila(tabla.getSelectedRow());
        if (e == null) return;
        esNuevo = false;
        txtCodigo.setText(e.getCodigo());
        txtCodigo.setEnabled(false);
        txtNombre.setText(e.getNombre());
        txtLatitud.setText(String.valueOf(e.getLatitud()));
        txtLongitud.setText(String.valueOf(e.getLongitud()));
        txtCiudad.setText(e.getDireccion().getCiudad());
        txtColonia.setText(e.getDireccion().getColonia());
        txtReferencia.setText(e.getDireccion().getReferencia());
        cboTecnico.setSelectedItem(e.getTecnico());
    }

    private void limpiar() {
        esNuevo = true;
        tabla.clearSelection();
        txtCodigo.setEnabled(true);
        for (JTextField t : new JTextField[]{txtCodigo, txtNombre, txtLatitud, txtLongitud, txtCiudad, txtColonia, txtReferencia}) {
            t.setText("");
        }
        txtCodigo.requestFocus();
    }

    private void guardar() {
        boolean ok = ejecutar(() -> {
            Estacion e = controlador.guardar(esNuevo, txtCodigo.getText(), txtNombre.getText(),
                    txtLatitud.getText(), txtLongitud.getText(), txtCiudad.getText(), txtColonia.getText(),
                    txtReferencia.getText(), (Tecnico) cboTecnico.getSelectedItem());
            refrescar();
            Mensajes.info(this, "Estación " + e.getCodigo() + " guardada.");
        });
        if (ok) limpiar();
    }

    private void eliminar() {
        Estacion e = modelo.getFila(tabla.getSelectedRow());
        if (e == null) {
            Mensajes.advertencia(this, "Seleccione una estación de la tabla.");
            return;
        }
        if (!Mensajes.confirmar(this, "¿Eliminar la estación " + e + "?")) return;
        if (ejecutar(() -> controlador.eliminar(e.getCodigo()))) {
            refrescar();
            limpiar();
        }
    }
}
