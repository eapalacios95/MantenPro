package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.EquipoControlador;
import hn.uth.poo.mantenpro.modelo.BombaCombustible;
import hn.uth.poo.mantenpro.modelo.Compresor;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.GeneradorElectrico;
import hn.uth.poo.mantenpro.modelo.TipoEquipo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/** CRUD de equipos por tipo y estado operativo, con JComboBox de estación y costo polimórfico. */
public class EquiposFrame extends MarcoInterno {

    private final EquipoControlador controlador = new EquipoControlador();
    private final ModeloTabla<Equipo> modelo = new ModeloTabla<Equipo>()
            .columna("Código", Equipo::getCodigo)
            .columna("Nombre", Equipo::getNombre)
            .columna("Tipo", Equipo::getTipo)
            .columna("Marca", Equipo::getMarca)
            .columna("Estación", e -> e.getEstacion().getCodigo())
            .columna("Horas", Equipo::getHorasUso)
            .columna("Estado", e -> e.isOperativo() ? "Operativo" : "FUERA DE SERVICIO")
            .columna("Datos propios", Equipo::getDatosEspecificos)
            .columna("Costo revisión", e -> UtilVista.lps(e.calcularCostoMantenimiento()));
    private final JTable tabla = new JTable(modelo);

    // formulario
    private final JTextField txtCodigo = new JTextField(8);
    private final JTextField txtNombre = new JTextField(16);
    private final JTextField txtMarca = new JTextField(12);
    private final JComboBox<TipoEquipo> cboTipo = new JComboBox<>(TipoEquipo.values());
    private final JTextField txtHoras = new JTextField("0", 8);
    private final JCheckBox chkOperativo = new JCheckBox("Operativo", true);
    private final JComboBox<Estacion> cboEstacion = new JComboBox<>();
    private final JTextField txtMangueras = new JTextField(5);
    private final JComboBox<String> cboCombustible = new JComboBox<>(new String[]{"Regular", "Súper", "Diésel"});
    private final JTextField txtPresion = new JTextField(5);
    private final JTextField txtPotencia = new JTextField(5);

    // filtros
    private final JComboBox<Opcion<TipoEquipo>> filtroTipo = new JComboBox<>();
    private final JComboBox<Opcion<Boolean>> filtroEstado = new JComboBox<>();
    private final JComboBox<Opcion<Estacion>> filtroEstacion = new JComboBox<>();

    private final JLabel lblTotal = new JLabel();
    private final JLabel lblDetalle = new JLabel(" ");
    private boolean esNuevo = true;

    public EquiposFrame() {
        super("Equipos", 980, 600);
        UtilVista.configurarTabla(tabla);
        txtCodigo.setToolTipText("Formato EQ-0001");

        Opcion.llenarConTodos(filtroTipo, "Todos los tipos", Arrays.asList(TipoEquipo.values()));
        filtroEstado.addItem(new Opcion<>("Todos los estados", null));
        filtroEstado.addItem(new Opcion<>("Operativos", Boolean.TRUE));
        filtroEstado.addItem(new Opcion<>("Fuera de servicio", Boolean.FALSE));

        JPanel formulario = UtilVista.formulario("Datos del equipo",
                "Código", txtCodigo, "Nombre", txtNombre,
                "Marca", txtMarca, "Tipo", cboTipo,
                "Horas de uso", txtHoras, "Estación", cboEstacion,
                "Estado", chkOperativo, "Mangueras (bomba)", txtMangueras,
                "Combustible (bomba)", cboCombustible, "Presión PSI (compresor)", txtPresion,
                "Potencia kW (generador)", txtPotencia, "", new JLabel());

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

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        filtros.add(filtroTipo);
        filtros.add(filtroEstado);
        filtros.add(filtroEstacion);
        filtroTipo.addActionListener(e -> ejecutar(this::cargarTabla));
        filtroEstado.addActionListener(e -> ejecutar(this::cargarTabla));
        filtroEstacion.addActionListener(e -> ejecutar(this::cargarTabla));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(formulario, BorderLayout.NORTH);
        norte.add(botones, BorderLayout.CENTER);
        norte.add(filtros, BorderLayout.SOUTH);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        JPanel sur = new JPanel(new BorderLayout());
        sur.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        sur.add(lblDetalle, BorderLayout.CENTER);
        sur.add(lblTotal, BorderLayout.EAST);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        cboTipo.addActionListener(e -> habilitarCamposPorTipo());
        habilitarCamposPorTipo();
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarSeleccion();
        });
    }

    @Override
    public void refrescar() {
        List<Estacion> estaciones = controlador.estaciones();
        UtilVista.llenarCombo(cboEstacion, estaciones);
        Opcion.llenarConTodos(filtroEstacion, "Todas las estaciones", estaciones);
        cargarTabla();
    }

    private void cargarTabla() {
        List<Equipo> equipos = controlador.filtrar(Opcion.valorDe(filtroTipo), Opcion.valorDe(filtroEstado),
                Opcion.valorDe(filtroEstacion));
        modelo.setFilas(equipos);
        lblTotal.setText(equipos.size() + " equipo(s) | Costo total de revisión: "
                + UtilVista.lps(controlador.costoTotal(equipos)));
    }

    /** Solo se habilitan los campos propios del tipo seleccionado. */
    private void habilitarCamposPorTipo() {
        TipoEquipo tipo = (TipoEquipo) cboTipo.getSelectedItem();
        txtMangueras.setEnabled(tipo == TipoEquipo.BOMBA_COMBUSTIBLE);
        cboCombustible.setEnabled(tipo == TipoEquipo.BOMBA_COMBUSTIBLE);
        txtPresion.setEnabled(tipo == TipoEquipo.COMPRESOR);
        txtPotencia.setEnabled(tipo == TipoEquipo.GENERADOR_ELECTRICO);
    }

    private void mostrarSeleccion() {
        Equipo e = modelo.getFila(tabla.getSelectedRow());
        if (e == null) return;
        esNuevo = false;
        txtCodigo.setText(e.getCodigo());
        txtCodigo.setEnabled(false);
        txtNombre.setText(e.getNombre());
        txtMarca.setText(e.getMarca());
        cboTipo.setSelectedItem(e.getTipo());
        txtHoras.setText(String.valueOf(e.getHorasUso()));
        chkOperativo.setSelected(e.isOperativo());
        cboEstacion.setSelectedItem(e.getEstacion());
        txtMangueras.setText("");
        txtPresion.setText("");
        txtPotencia.setText("");
        // Mostrar en el formulario los datos propios de la subclase
        switch (e.getTipo()) {
            case BOMBA_COMBUSTIBLE:
                BombaCombustible b = (BombaCombustible) e;
                txtMangueras.setText(String.valueOf(b.getNumeroMangueras()));
                cboCombustible.setSelectedItem(b.getTipoCombustible());
                break;
            case COMPRESOR:
                txtPresion.setText(String.valueOf(((Compresor) e).getPresionMaximaPsi()));
                break;
            default:
                txtPotencia.setText(String.valueOf(((GeneradorElectrico) e).getPotenciaKw()));
                break;
        }
        // detalleCosto() es polimórfico: cada subclase explica su propio cálculo
        lblDetalle.setText("Costo de " + e.getCodigo() + ": " + e.detalleCosto());
    }

    private void limpiar() {
        esNuevo = true;
        tabla.clearSelection();
        txtCodigo.setEnabled(true);
        for (JTextField t : new JTextField[]{txtCodigo, txtNombre, txtMarca, txtMangueras, txtPresion, txtPotencia}) {
            t.setText("");
        }
        txtHoras.setText("0");
        chkOperativo.setSelected(true);
        lblDetalle.setText(" ");
        txtCodigo.requestFocus();
    }

    private void guardar() {
        boolean ok = ejecutar(() -> {
            Equipo e = controlador.guardar(esNuevo, txtCodigo.getText(), txtNombre.getText(), txtMarca.getText(),
                    (TipoEquipo) cboTipo.getSelectedItem(), txtHoras.getText(), chkOperativo.isSelected(),
                    (Estacion) cboEstacion.getSelectedItem(), txtMangueras.getText(),
                    (String) cboCombustible.getSelectedItem(), txtPresion.getText(), txtPotencia.getText());
            cargarTabla();
            Mensajes.info(this, "Equipo " + e.getCodigo() + " guardado.\nCosto de revisión: " + e.detalleCosto());
        });
        if (ok) limpiar();
    }

    private void eliminar() {
        Equipo e = modelo.getFila(tabla.getSelectedRow());
        if (e == null) {
            Mensajes.advertencia(this, "Seleccione un equipo de la tabla.");
            return;
        }
        if (!Mensajes.confirmar(this, "¿Eliminar el equipo " + e.getCodigo() + "?")) return;
        if (ejecutar(() -> controlador.eliminar(e.getCodigo()))) {
            cargarTabla();
            limpiar();
        }
    }
}
