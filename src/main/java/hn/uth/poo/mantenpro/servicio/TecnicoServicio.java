package hn.uth.poo.mantenpro.servicio;

import hn.uth.poo.mantenpro.dao.EstacionDAO;
import hn.uth.poo.mantenpro.dao.TecnicoDAO;
import hn.uth.poo.mantenpro.dao.TicketDAO;
import hn.uth.poo.mantenpro.excepciones.EntidadNoEncontradaException;
import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Validaciones;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Lógica de negocio de técnicos. */
public class TecnicoServicio {

    private final TecnicoDAO tecnicoDAO;
    private final EstacionDAO estacionDAO;
    private final TicketDAO ticketDAO;

    public TecnicoServicio() {
        this(new TecnicoDAO(), new EstacionDAO(), new TicketDAO());
    }

    public TecnicoServicio(TecnicoDAO tecnicoDAO, EstacionDAO estacionDAO, TicketDAO ticketDAO) {
        this.tecnicoDAO = tecnicoDAO;
        this.estacionDAO = estacionDAO;
        this.ticketDAO = ticketDAO;
    }

    public List<Tecnico> listar() {
        return tecnicoDAO.listar();
    }

    /** Técnicos indexados por código (Map para búsquedas rápidas). */
    public Map<String, Tecnico> mapaPorCodigo() {
        return listar().stream().collect(Collectors.toMap(Tecnico::getCodigo, Function.identity(),
                (a, b) -> a, LinkedHashMap::new));
    }

    public Tecnico buscar(String codigo) {
        return tecnicoDAO.buscarPorId(codigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el técnico " + codigo + "."));
    }

    public Tecnico crear(String codigo, String nombre, String telefono) {
        Tecnico t = new Tecnico(codigo, nombre, telefono); // el constructor valida
        if (tecnicoDAO.existe(t.getCodigo())) {
            throw new ValidacionException("Ya existe un técnico con el código " + t.getCodigo() + ".");
        }
        tecnicoDAO.insertar(t);
        return t;
    }

    public Tecnico actualizar(String codigo, String nombre, String telefono) {
        Tecnico t = buscar(Validaciones.codigo(codigo, "Código"));
        t.setNombre(nombre);
        t.setTelefono(telefono);
        tecnicoDAO.actualizar(t);
        return t;
    }

    public void eliminar(String codigo) {
        Tecnico t = buscar(codigo);
        int estaciones = estacionDAO.contarPorTecnico(t.getCodigo());
        if (estaciones > 0) {
            throw new ReglaNegocioException("No se puede eliminar a " + t.getNombre() + ": es responsable de "
                    + estaciones + " estación(es). Asigne otro técnico primero.");
        }
        int tickets = ticketDAO.contarPorTecnico(t.getCodigo());
        if (tickets > 0) {
            throw new ReglaNegocioException("No se puede eliminar a " + t.getNombre() + ": tiene " + tickets
                    + " ticket(s) en su historial.");
        }
        tecnicoDAO.eliminar(t.getCodigo());
    }
}
