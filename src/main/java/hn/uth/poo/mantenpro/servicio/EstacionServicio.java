package hn.uth.poo.mantenpro.servicio;

import hn.uth.poo.mantenpro.dao.EstacionDAO;
import hn.uth.poo.mantenpro.dao.TecnicoDAO;
import hn.uth.poo.mantenpro.dao.TicketDAO;
import hn.uth.poo.mantenpro.excepciones.EntidadNoEncontradaException;
import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import java.util.List;

/** Lógica de negocio de estaciones. */
public class EstacionServicio {

    private final EstacionDAO estacionDAO;
    private final TecnicoDAO tecnicoDAO;
    private final TicketDAO ticketDAO;

    public EstacionServicio() {
        this(new EstacionDAO(), new TecnicoDAO(), new TicketDAO());
    }

    public EstacionServicio(EstacionDAO estacionDAO, TecnicoDAO tecnicoDAO, TicketDAO ticketDAO) {
        this.estacionDAO = estacionDAO;
        this.tecnicoDAO = tecnicoDAO;
        this.ticketDAO = ticketDAO;
    }

    public List<Estacion> listar() {
        return estacionDAO.listar();
    }

    public Estacion buscar(String codigo) {
        return estacionDAO.buscarPorId(codigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe la estación " + codigo + "."));
    }

    public Estacion crear(String codigo, String nombre, double latitud, double longitud,
                          String ciudad, String colonia, String referencia, String tecnicoCodigo) {
        Estacion e = new Estacion(codigo, nombre, latitud, longitud, ciudad, colonia, referencia, buscarTecnico(tecnicoCodigo));
        if (estacionDAO.existe(e.getCodigo())) {
            throw new ValidacionException("Ya existe una estación con el código " + e.getCodigo() + ".");
        }
        estacionDAO.insertar(e);
        return e;
    }

    public Estacion actualizar(String codigo, String nombre, double latitud, double longitud,
                               String ciudad, String colonia, String referencia, String tecnicoCodigo) {
        Estacion e = buscar(codigo);
        e.setNombre(nombre);
        e.setLatitud(latitud);
        e.setLongitud(longitud);
        e.cambiarDireccion(ciudad, colonia, referencia);
        e.setTecnico(buscarTecnico(tecnicoCodigo));
        estacionDAO.actualizar(e);
        return e;
    }

    /** Regla: no se elimina una estación que tenga tickets abiertos. */
    public void eliminar(String codigo) {
        Estacion e = buscar(codigo);
        int abiertos = ticketDAO.contarNoCerradosPorEstacion(e.getCodigo());
        if (abiertos > 0) {
            throw new ReglaNegocioException("No se puede eliminar la estación " + e.getNombre() + ": tiene "
                    + abiertos + " ticket(s) ABIERTO o EN_PROCESO.");
        }
        if (!e.getEquipos().isEmpty()) {
            throw new ReglaNegocioException("No se puede eliminar la estación " + e.getNombre() + ": tiene "
                    + e.getEquipos().size() + " equipo(s) registrados. Elimínelos o muévalos primero.");
        }
        estacionDAO.eliminar(e.getCodigo());
    }

    private Tecnico buscarTecnico(String codigo) {
        if (codigo == null) {
            throw new ValidacionException("Debe seleccionar el técnico responsable.");
        }
        return tecnicoDAO.buscarPorId(codigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe el técnico " + codigo + "."));
    }
}
