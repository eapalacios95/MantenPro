package hn.uth.poo.mantenpro.servicio;

import hn.uth.poo.mantenpro.dao.EquipoDAO;
import hn.uth.poo.mantenpro.dao.TecnicoDAO;
import hn.uth.poo.mantenpro.dao.TicketDAO;
import hn.uth.poo.mantenpro.excepciones.EntidadNoEncontradaException;
import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.EstadoTicket;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.RegistroAtencion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lógica de negocio de tickets. Aquí se validan las reglas obligatorias:
 * 1. ABIERTO -> EN_PROCESO -> CERRADO; un CERRADO no cambia.
 * 2. Un técnico no puede tener más de 5 tickets EN_PROCESO.
 * 3. Un ticket de prioridad ALTA deja el equipo fuera de servicio.
 * 4. (en EstacionServicio / EquipoServicio) no se elimina estación ni equipo con tickets abiertos.
 */
public class TicketServicio {

    public static final int MAX_TICKETS_EN_PROCESO = 5;

    private final TicketDAO ticketDAO;
    private final EquipoDAO equipoDAO;
    private final TecnicoDAO tecnicoDAO;

    public TicketServicio() {
        this(new TicketDAO(), new EquipoDAO(), new TecnicoDAO());
    }

    public TicketServicio(TicketDAO ticketDAO, EquipoDAO equipoDAO, TecnicoDAO tecnicoDAO) {
        this.ticketDAO = ticketDAO;
        this.equipoDAO = equipoDAO;
        this.tecnicoDAO = tecnicoDAO;
    }

    public List<Ticket> listar() {
        return ticketDAO.listar();
    }

    /** Filtros por estado, prioridad y estación con streams/lambdas. null = sin filtro. */
    public List<Ticket> filtrar(EstadoTicket estado, Prioridad prioridad, String estacionCodigo) {
        return listar().stream()
                .filter(t -> estado == null || t.getEstado() == estado)
                .filter(t -> prioridad == null || t.getPrioridad() == prioridad)
                .filter(t -> estacionCodigo == null
                        || (t.getEquipo().getEstacion() != null
                        && t.getEquipo().getEstacion().getCodigo().equals(estacionCodigo)))
                .collect(Collectors.toList());
    }

    /** Cantidad de tickets por estado (Map con llave enum). */
    public Map<EstadoTicket, Long> resumenPorEstado(List<Ticket> tickets) {
        Map<EstadoTicket, Long> resumen = new EnumMap<>(EstadoTicket.class);
        for (EstadoTicket e : EstadoTicket.values()) {
            resumen.put(e, 0L);
        }
        resumen.putAll(tickets.stream().collect(Collectors.groupingBy(Ticket::getEstado, Collectors.counting())));
        return resumen;
    }

    /** Suma polimórfica del costo de los tickets (cada uno usa el cálculo de su equipo). */
    public double costoTotal(List<Ticket> tickets) {
        return tickets.stream().mapToDouble(Ticket::getCosto).sum();
    }

    public Ticket buscar(int numero) {
        return ticketDAO.buscarPorId(numero)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el ticket " + String.format("TK-%04d", numero) + "."));
    }

    /** Crea un ticket ABIERTO. Si la prioridad es ALTA el equipo queda fuera de servicio (regla 3). */
    public Ticket crear(String equipoCodigo, String tecnicoCodigo, String descripcion, Prioridad prioridad) {
        if (equipoCodigo == null) {
            throw new ValidacionException("Debe seleccionar el equipo.");
        }
        if (tecnicoCodigo == null) {
            throw new ValidacionException("Debe seleccionar el técnico.");
        }
        Equipo equipo = equipoDAO.buscarPorId(equipoCodigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el equipo " + equipoCodigo + "."));
        Tecnico tecnico = buscarTecnico(tecnicoCodigo);
        Ticket ticket = new Ticket(equipo, tecnico, descripcion, prioridad); // valida descripción >= 10
        if (prioridad == Prioridad.ALTA) {
            equipo.marcarFueraDeServicio();
        }
        ticketDAO.insertar(ticket); // transacción: ticket + estado del equipo
        return ticket;
    }

    /** Verifica si el ticket puede pasar al estado destino; lanza ReglaNegocioException si no. */
    public void verificarTransicion(int numero, EstadoTicket destino) {
        Ticket t = buscar(numero);
        t.verificarTransicion(destino);
        if (destino == EstadoTicket.EN_PROCESO) {
            verificarCargaTecnico(t.getTecnico());
        }
    }

    /** ABIERTO -> EN_PROCESO, respetando el máximo de 5 tickets en proceso por técnico (regla 2). */
    public Ticket iniciarAtencion(int numero) {
        Ticket t = buscar(numero);
        t.verificarTransicion(EstadoTicket.EN_PROCESO);
        verificarCargaTecnico(t.getTecnico());
        t.iniciarAtencion();
        ticketDAO.actualizar(t);
        return t;
    }

    public RegistroAtencion registrarAtencion(int numero, String detalle, double horas, String repuestos) {
        Ticket t = buscar(numero);
        RegistroAtencion r = t.registrarAtencion(LocalDate.now(), detalle, horas, repuestos);
        ticketDAO.agregarAtencion(t, r);
        return r;
    }

    /** EN_PROCESO -> CERRADO con transacción (atención final + estado + equipo operativo). */
    public Ticket cerrar(int numero, String detalleFinal, double horas, String repuestos) {
        Ticket t = buscar(numero);
        RegistroAtencion registroFinal = t.cerrar(detalleFinal, horas, repuestos);
        ticketDAO.cerrarTicket(t, registroFinal);
        return t;
    }

    /** Cambia el técnico de un ticket no cerrado; si está EN_PROCESO revisa la carga del nuevo técnico. */
    public Ticket reasignar(int numero, String tecnicoCodigo) {
        Ticket t = buscar(numero);
        Tecnico nuevo = buscarTecnico(tecnicoCodigo);
        if (t.getEstado() == EstadoTicket.EN_PROCESO && !nuevo.equals(t.getTecnico())) {
            verificarCargaTecnico(nuevo);
        }
        t.setTecnico(nuevo);
        ticketDAO.actualizar(t);
        return t;
    }

    private void verificarCargaTecnico(Tecnico tecnico) {
        int enProceso = ticketDAO.contarPorTecnicoYEstado(tecnico.getCodigo(), EstadoTicket.EN_PROCESO);
        if (enProceso >= MAX_TICKETS_EN_PROCESO) {
            throw new ReglaNegocioException("El técnico " + tecnico.getNombre() + " ya tiene " + enProceso
                    + " tickets EN_PROCESO (máximo " + MAX_TICKETS_EN_PROCESO + ").");
        }
    }

    private Tecnico buscarTecnico(String codigo) {
        return tecnicoDAO.buscarPorId(codigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el técnico " + codigo + "."));
    }
}
