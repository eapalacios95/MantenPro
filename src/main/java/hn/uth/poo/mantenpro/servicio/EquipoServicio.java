package hn.uth.poo.mantenpro.servicio;

import hn.uth.poo.mantenpro.dao.EquipoDAO;
import hn.uth.poo.mantenpro.dao.EstacionDAO;
import hn.uth.poo.mantenpro.dao.TicketDAO;
import hn.uth.poo.mantenpro.excepciones.EntidadNoEncontradaException;
import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Mantenible;
import hn.uth.poo.mantenpro.modelo.TipoEquipo;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Lógica de negocio de equipos. */
public class EquipoServicio {

    private final EquipoDAO equipoDAO;
    private final EstacionDAO estacionDAO;
    private final TicketDAO ticketDAO;

    public EquipoServicio() {
        this(new EquipoDAO(), new EstacionDAO(), new TicketDAO());
    }

    public EquipoServicio(EquipoDAO equipoDAO, EstacionDAO estacionDAO, TicketDAO ticketDAO) {
        this.equipoDAO = equipoDAO;
        this.estacionDAO = estacionDAO;
        this.ticketDAO = ticketDAO;
    }

    public List<Equipo> listar() {
        return equipoDAO.listar();
    }

    /**
     * Filtra con streams y lambdas. Un parámetro null significa "todos".
     * @param operativo true = operativos, false = fuera de servicio, null = todos
     */
    public List<Equipo> filtrar(TipoEquipo tipo, Boolean operativo, String estacionCodigo) {
        return listar().stream()
                .filter(e -> tipo == null || e.getTipo() == tipo)
                .filter(e -> operativo == null || e.isOperativo() == operativo)
                .filter(e -> estacionCodigo == null || e.getEstacion().getCodigo().equals(estacionCodigo))
                .sorted(Comparator.comparing(Equipo::getCodigo))
                .collect(Collectors.toList());
    }

    public Map<String, Equipo> mapaPorCodigo() {
        return listar().stream().collect(Collectors.toMap(Equipo::getCodigo, Function.identity()));
    }

    public Equipo buscar(String codigo) {
        return equipoDAO.buscarPorId(codigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el equipo " + codigo + "."));
    }

    /** Registra un equipo nuevo en una estación. Un código repetido se rechaza. */
    public Equipo crear(Equipo equipo, String estacionCodigo) {
        if (equipoDAO.existe(equipo.getCodigo())) {
            throw new ValidacionException("Ya existe un equipo con el código " + equipo.getCodigo() + ".");
        }
        buscarEstacion(estacionCodigo).agregarEquipo(equipo);
        equipoDAO.insertar(equipo);
        return equipo;
    }

    /**
     * Actualiza un equipo existente. No permite marcarlo operativo si tiene un ticket ALTA sin cerrar,
     * porque ese ticket lo dejó fuera de servicio.
     */
    public Equipo actualizar(Equipo equipo, String estacionCodigo) {
        Equipo actual = buscar(equipo.getCodigo());
        if (equipo.isOperativo() && !actual.isOperativo()
                && ticketDAO.contarAltaNoCerradosPorEquipo(equipo.getCodigo()) > 0) {
            throw new ReglaNegocioException("El equipo " + equipo.getCodigo()
                    + " tiene un ticket de prioridad ALTA sin cerrar; seguirá fuera de servicio hasta cerrarlo.");
        }
        buscarEstacion(estacionCodigo).agregarEquipo(equipo);
        equipoDAO.actualizar(equipo);
        return equipo;
    }

    /** Regla: no se elimina un equipo que tenga tickets abiertos. */
    public void eliminar(String codigo) {
        Equipo e = buscar(codigo);
        int abiertos = ticketDAO.contarNoCerradosPorEquipo(codigo);
        if (abiertos > 0) {
            throw new ReglaNegocioException("No se puede eliminar el equipo " + codigo + ": tiene " + abiertos
                    + " ticket(s) ABIERTO o EN_PROCESO.");
        }
        int historial = ticketDAO.contarPorEquipo(codigo);
        if (historial > 0) {
            throw new ReglaNegocioException("No se puede eliminar el equipo " + codigo + ": tiene " + historial
                    + " ticket(s) cerrados en su historial. Puede marcarlo como fuera de servicio.");
        }
        equipoDAO.eliminar(e.getCodigo());
    }

    /**
     * POLIMORFISMO: suma el costo de cualquier lista de Mantenible.
     * No se pregunta el tipo de cada objeto: cada subclase aplica su propio cálculo.
     */
    public static double costoTotal(List<? extends Mantenible> elementos) {
        return elementos.stream().mapToDouble(Mantenible::calcularCostoMantenimiento).sum();
    }

    private Estacion buscarEstacion(String codigo) {
        if (codigo == null) {
            throw new ValidacionException("Debe seleccionar la estación del equipo.");
        }
        return estacionDAO.buscarPorId(codigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe la estación " + codigo + "."));
    }
}
