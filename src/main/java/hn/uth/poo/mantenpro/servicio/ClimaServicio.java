package hn.uth.poo.mantenpro.servicio;

import hn.uth.poo.mantenpro.dao.ClimaDAO;
import hn.uth.poo.mantenpro.dao.EstacionDAO;
import hn.uth.poo.mantenpro.excepciones.EntidadNoEncontradaException;
import hn.uth.poo.mantenpro.integracion.ClienteClima;
import hn.uth.poo.mantenpro.integracion.ClimaActual;
import hn.uth.poo.mantenpro.modelo.Estacion;
import java.util.List;

/** Consulta el clima de una estación con Open-Meteo y guarda el resultado en SQLite. */
public class ClimaServicio {

    private final ClienteClima cliente;
    private final EstacionDAO estacionDAO;
    private final ClimaDAO climaDAO;

    public ClimaServicio() {
        this(new ClienteClima(), new EstacionDAO(), new ClimaDAO());
    }

    public ClimaServicio(ClienteClima cliente, EstacionDAO estacionDAO, ClimaDAO climaDAO) {
        this.cliente = cliente;
        this.estacionDAO = estacionDAO;
        this.climaDAO = climaDAO;
    }

    public ClimaActual consultar(String estacionCodigo) {
        Estacion e = estacionDAO.buscarPorId(estacionCodigo)
                .orElseThrow(() -> new EntidadNoEncontradaException("No existe la estación " + estacionCodigo + "."));
        ClimaActual clima = cliente.consultar(e.getLatitud(), e.getLongitud());
        climaDAO.guardar(e.getCodigo(), clima);
        return clima;
    }

    public List<ClimaActual> historial(String estacionCodigo) {
        return climaDAO.listarUltimas(estacionCodigo, 10);
    }
}
