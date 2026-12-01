package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.TicketControlador;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.EstadoTicket;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.RegistroAtencion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

/** Gestión de tickets: crear, cambiar estado, registrar atenciones, filtros y costos. */
public class TicketsFrame extends MarcoInterno {

    private final TicketControlador controlador = new TicketControlador();
    private final ModeloTabla<Ticket> modelo = new ModeloTabla<Ticket>()
            .columna("Número", Ticket::getNumeroFormateado)
            .columna("Fecha", t -> t.getFecha().format(Ticket.FORMATO_FECHA))
            .columna("Estación", t -> t.getEquipo().getEstacion().getNombre())
            .columna("Equipo", t -> t.getEquipo().getCodigo() + " " + t.getEquipo().getNombre())
            .columna("Técnico", t -> t.getTecnico().getNombre())
            .columna("Prioridad", Ticket::getPrioridad)
            .columna("Estado", Ticket::getEstado)
            .columna("Costo", t -> UtilVista.lps(t.getCosto()));
    private final JTable tabla = new JTable(modelo);

    private final JComboBox<Opcion<EstadoTicket>> filtroEstado = new JComboBox<>();
    private final JComboBox<Opcion<Prioridad>> filtroPrioridad = new JComboBox<>();
    private final JComboBox<Opcion<Estacion>> filtroEstacion = new JComboBox<>();
    private final JComboBox<EstadoTicket> cboDestino = new JComboBox<>(EstadoTicket.values());
    private final JTextArea txtDetalle = new JTextArea();
    private final JLabel lblResumen = new JLabel();

    public TicketsFrame() {
        super("Tickets de mantenimiento", 1060, 600);
        UtilVista.configurarTabla(tabla);
        Opcion.llenarConTodos(filtroEstado, "Todos los estados", Arrays.asList(EstadoTicket.values()));
        Opcion.llenarConTodos(filtroPrioridad, "Todas las prioridades", Arrays.asList(Prioridad.values()));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.setBorder(BorderFactory.createTitledBorder("Consultas"));
        filtros.add(new JLabel("Estado:"));
        filtros.add(filtroEstado);
        filtros.add(new JLabel("Prioridad:"));
        filtros.add(filtroPrioridad);
        filtros.add(new JLabel("Estación:"));
        filtros.add(filtroEstacion);
        JButton btnAbiertos = new JButton("Ver abiertos");
        btnAbiertos.addActionListener(e -> filtroEstado.setSelectedIndex(1 + EstadoTicket.ABIERTO.ordinal()));
        filtros.add(btnAbiertos);
        filtroEstado.addActionListener(e -> ejecutar(this::cargarTabla));
        filtroPrioridad.addActionListener(e -> ejecutar(this::cargarTabla));
        filtroEstacion.addActionListener(e -> ejecutar(this::cargarTabla));

        JButton btnNuevo = new JButton("Nuevo ticket");
        JButton btnIniciar = new JButton("Iniciar atención");
        JButton btnAtencion = new JButton("Registrar atención");
        JButton btnCerrar = new JButton("Cerrar ticket");
        JButton btnAplicar = new JButton("Aplicar");
        JButton btnReasignar = new JButton("Reasignar técnico");
        btnNuevo.addActionListener(e -> nuevo());
        btnIniciar.addActionListener(e -> cambiarEstado(EstadoTicket.EN_PROCESO));
        btnCerrar.addActionListener(e -> cambiarEstado(EstadoTicket.CERRADO));
        btnAplicar.addActionListener(e -> cambiarEstado((EstadoTicket) cboDestino.getSelectedItem()));
        btnAtencion.addActionListener(e -> registrarAtencion());
        btnReasignar.addActionListener(e -> reasignar());

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(btnNuevo);
        acciones.add(btnIniciar);
        acciones.add(btnAtencion);
        acciones.add(btnCerrar);
        acciones.add(btnReasignar);
        acciones.add(new JLabel("   Cambiar estado a:"));
        acciones.add(cboDestino);
        acciones.add(btnAplicar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(acciones, BorderLayout.NORTH);
        norte.add(filtros, BorderLayout.SOUTH);

        txtDetalle.setEditable(false);
        txtDetalle.setLineWrap(true);
        txtDetalle.setWrapStyleWord(true);
        txtDetalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane detalle = new JScrollPane(txtDetalle);
        detalle.setBorder(BorderFactory.createTitledBorder("Detalle del ticket"));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tabla), detalle);
        split.setResizeWeight(0.68);

        lblResumen.setFont(lblResumen.getFont().deriveFont(Font.BOLD));
        lblResumen.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(norte, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(lblResumen, BorderLayout.SOUTH);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalle();
        });
    }

    @Override
    public void refrescar() {
        Opcion.llenarConTodos(filtroEstacion, "Todas las estaciones", controlador.estaciones());
        cargarTabla();
    }

    private void cargarTabla() {
        Ticket seleccionado = seleccionado();
        List<Ticket> tickets = controlador.filtrar(Opcion.valorDe(filtroEstado), Opcion.valorDe(filtroPrioridad),
                Opcion.valorDe(filtroEstacion));
        modelo.setFilas(tickets);
        Map<EstadoTicket, Long> r = controlador.resumen(tickets);
        lblResumen.setText(String.format("%d ticket(s)  |  Abiertos: %d  |  En proceso: %d  |  Cerrados: %d  |  Costo total: %s",
                tickets.size(), r.get(EstadoTicket.ABIERTO), r.get(EstadoTicket.EN_PROCESO), r.get(EstadoTicket.CERRADO),
                UtilVista.lps(controlador.costoTotal(tickets))));
        if (seleccionado != null) {
            for (int i = 0; i < tickets.size(); i++) {
                if (tickets.get(i).getNumero() == seleccionado.getNumero()) {
                    tabla.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        mostrarDetalle();
    }

    private Ticket seleccionado() {
        return modelo.getFila(tabla.getSelectedRow());
    }

    private Ticket requerirSeleccion() {
        Ticket t = seleccionado();
        if (t == null) {
            Mensajes.advertencia(this, "Seleccione un ticket de la tabla.");
        }
        return t;
    }

    private void mostrarDetalle() {
        Ticket t = seleccionado();
        if (t == null) {
            txtDetalle.setText("Seleccione un ticket para ver su detalle.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(t.getNumeroFormateado()).append("  [").append(t.getEstado()).append("]\n");
        sb.append("Fecha:     ").append(t.getFecha().format(Ticket.FORMATO_FECHA)).append('\n');
        sb.append("Estación:  ").append(t.getEquipo().getEstacion()).append('\n');
        sb.append("Equipo:    ").append(t.getEquipo()).append('\n');
        sb.append("Estado eq: ").append(t.getEquipo().isOperativo() ? "Operativo" : "FUERA DE SERVICIO").append('\n');
        sb.append("Técnico:   ").append(t.getTecnico()).append('\n');
        sb.append("Prioridad: ").append(t.getPrioridad()).append("\n\n");
        sb.append("Descripción:\n").append(t.getDescripcion()).append("\n\n");
        sb.append("Costo de mantenimiento:\n").append(t.getEquipo().detalleCosto()).append("\n\n");
        sb.append("Atenciones (").append(t.getAtenciones().size()).append(") - ")
                .append(t.getHorasTotales()).append(" h en total:\n");
        for (RegistroAtencion r : t.getAtenciones()) {
            sb.append(" • ").append(r).append('\n');
        }
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    private void nuevo() {
        ejecutar(() -> {
            Ticket t = NuevoTicketDialog.mostrar(this, controlador);
            if (t != null) {
                cargarTabla();
                String extra = t.getPrioridad() == Prioridad.ALTA
                        ? "\nPrioridad ALTA: el equipo " + t.getEquipo().getCodigo() + " quedó FUERA DE SERVICIO." : "";
                Mensajes.info(this, "Ticket " + t.getNumeroFormateado() + " creado." + extra);
            }
        });
    }

    /** Valida la transición en el servicio antes de pedir datos; las inválidas se rechazan con mensaje. */
    private void cambiarEstado(EstadoTicket destino) {
        Ticket t = requerirSeleccion();
        if (t == null) return;
        ejecutar(() -> {
            controlador.verificarTransicion(t.getNumero(), destino);
            if (destino == EstadoTicket.EN_PROCESO) {
                controlador.iniciarAtencion(t.getNumero());
                Mensajes.info(this, t.getNumeroFormateado() + " ahora está EN_PROCESO.");
            } else if (destino == EstadoTicket.CERRADO) {
                boolean ok = AtencionDialog.mostrar(this, "Cerrar " + t.getNumeroFormateado(),
                        "Atención final: al guardar, el ticket se cierra y el equipo vuelve a estar operativo.",
                        (detalle, horas, repuestos) -> controlador.cerrar(t.getNumero(), detalle, horas, repuestos));
                if (ok) {
                    Mensajes.info(this, t.getNumeroFormateado() + " CERRADO. El equipo "
                            + t.getEquipo().getCodigo() + " volvió a estar operativo.");
                }
            }
            cargarTabla();
        });
    }

    private void registrarAtencion() {
        Ticket t = requerirSeleccion();
        if (t == null) return;
        if (t.getEstado() != EstadoTicket.EN_PROCESO) {
            Mensajes.advertencia(this, "Solo se registran atenciones en tickets EN_PROCESO. "
                    + t.getNumeroFormateado() + " está " + t.getEstado() + ".");
            return;
        }
        boolean ok = AtencionDialog.mostrar(this, "Registrar atención " + t.getNumeroFormateado(),
                "Atención parcial del ticket " + t.getNumeroFormateado(),
                (detalle, horas, repuestos) -> controlador.registrarAtencion(t.getNumero(), detalle, horas, repuestos));
        if (ok) ejecutar(this::cargarTabla);
    }

    private void reasignar() {
        Ticket t = requerirSeleccion();
        if (t == null) return;
        ejecutar(() -> {
            Tecnico[] tecnicos = controlador.tecnicos().toArray(new Tecnico[0]);
            Tecnico nuevo = (Tecnico) JOptionPane.showInputDialog(this, "Nuevo técnico para " + t.getNumeroFormateado() + ":",
                    "Reasignar técnico", JOptionPane.QUESTION_MESSAGE, null, tecnicos, t.getTecnico());
            if (nuevo != null) {
                controlador.reasignar(t.getNumero(), nuevo);
                cargarTabla();
            }
        });
    }
}
