package hn.uth.poo.mantenpro.vista;

import hn.uth.poo.mantenpro.controlador.TicketControlador;
import hn.uth.poo.mantenpro.excepciones.MantenProException;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** Formulario para crear un ticket. El número y la fecha se generan automáticamente. */
public class NuevoTicketDialog extends JDialog {

    private final TicketControlador controlador;
    private final List<Equipo> todosLosEquipos;
    private final JComboBox<Estacion> cboEstacion = new JComboBox<>();
    private final JComboBox<Equipo> cboEquipo = new JComboBox<>();
    private final JComboBox<Tecnico> cboTecnico = new JComboBox<>();
    private final JComboBox<Prioridad> cboPrioridad = new JComboBox<>(Prioridad.values());
    private final JTextArea txtDescripcion = new JTextArea(4, 36);
    private Ticket creado;

    private NuevoTicketDialog(Component padre, TicketControlador controlador) {
        super(SwingUtilities.getWindowAncestor(padre), "Nuevo ticket", ModalityType.APPLICATION_MODAL);
        this.controlador = controlador;
        this.todosLosEquipos = controlador.equipos();
        UtilVista.llenarCombo(cboEstacion, controlador.estaciones());
        UtilVista.llenarCombo(cboTecnico, controlador.tecnicos());
        cboPrioridad.setSelectedItem(Prioridad.MEDIA);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        JLabel lblNumero = new JLabel("Se genera al guardar");
        JLabel lblFecha = new JLabel(LocalDateTime.now().format(Ticket.FORMATO_FECHA));
        JPanel form = UtilVista.formulario("Datos del ticket",
                "Número", lblNumero, "Fecha", lblFecha,
                "Estación", cboEstacion, "Equipo", cboEquipo,
                "Técnico", cboTecnico, "Prioridad", cboPrioridad);

        JPanel desc = new JPanel(new BorderLayout());
        desc.setBorder(BorderFactory.createTitledBorder("Descripción de la falla (mínimo 10 caracteres)"));
        desc.add(new JScrollPane(txtDescripcion));

        JLabel aviso = new JLabel("Prioridad ALTA: el equipo quedará FUERA DE SERVICIO hasta cerrar el ticket.");
        aviso.setForeground(UtilVista.ROJO);

        JButton btnGuardar = new JButton("Crear ticket");
        JButton btnCancelar = new JButton("Cancelar");
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnGuardar);
        botones.add(btnCancelar);

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(aviso, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(6, 6));
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        raiz.add(form, BorderLayout.NORTH);
        raiz.add(desc, BorderLayout.CENTER);
        raiz.add(sur, BorderLayout.SOUTH);
        setContentPane(raiz);

        cboEstacion.addActionListener(e -> filtrarPorEstacion());
        filtrarPorEstacion();
        pack();
        setLocationRelativeTo(padre);
    }

    /** Al elegir estación se muestran solo sus equipos y se sugiere su técnico responsable. */
    private void filtrarPorEstacion() {
        Estacion est = (Estacion) cboEstacion.getSelectedItem();
        List<Equipo> equipos = todosLosEquipos.stream()
                .filter(eq -> est != null && est.equals(eq.getEstacion()))
                .collect(Collectors.toList());
        UtilVista.llenarCombo(cboEquipo, equipos);
        if (est != null) {
            cboTecnico.setSelectedItem(est.getTecnico());
        }
    }

    private void guardar() {
        try {
            creado = controlador.crear((Equipo) cboEquipo.getSelectedItem(), (Tecnico) cboTecnico.getSelectedItem(),
                    txtDescripcion.getText(), (Prioridad) cboPrioridad.getSelectedItem());
            dispose();
        } catch (MantenProException ex) {
            Mensajes.advertencia(this, ex.getMessage());
        }
    }

    /** @return el ticket creado o null si se canceló */
    public static Ticket mostrar(Component padre, TicketControlador controlador) {
        NuevoTicketDialog d = new NuevoTicketDialog(padre, controlador);
        d.setVisible(true);
        return d.creado;
    }
}
