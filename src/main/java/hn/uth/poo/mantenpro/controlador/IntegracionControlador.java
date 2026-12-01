package hn.uth.poo.mantenpro.controlador;

import hn.uth.poo.mantenpro.integracion.ClimaActual;
import hn.uth.poo.mantenpro.integracion.RespuestaPublicacion;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Ticket;
import hn.uth.poo.mantenpro.servicio.ClimaServicio;
import hn.uth.poo.mantenpro.servicio.EstacionServicio;
import hn.uth.poo.mantenpro.servicio.PublicacionServicio;
import java.util.List;

/** Intermediario entre las ventanas de integración REST y los servicios. */
public class IntegracionControlador {

    private final ClimaServicio climaServicio = new ClimaServicio();
    private final PublicacionServicio publicacionServicio = new PublicacionServicio();
    private final EstacionServicio estacionServicio = new EstacionServicio();

    public List<Estacion> estaciones() {
        return estacionServicio.listar();
    }

    public ClimaActual consultarClima(Estacion estacion) {
        if (estacion == null) {
            throw new hn.uth.poo.mantenpro.excepciones.ValidacionException("Seleccione una estación.");
        }
        return climaServicio.consultar(estacion.getCodigo());
    }

    public List<ClimaActual> historialClima(Estacion estacion) {
        return climaServicio.historial(estacion.getCodigo());
    }

    public List<Ticket> ticketsCerrados() {
        return publicacionServicio.ticketsCerrados();
    }

    public String vistaPrevia(Ticket t) {
        return publicacionServicio.vistaPreviaJson(t.getNumero());
    }

    public RespuestaPublicacion publicar(Ticket t) {
        return publicacionServicio.publicar(t.getNumero());
    }

    public RespuestaPublicacion actualizar(Ticket t, String idRemoto) {
        return publicacionServicio.actualizar(t.getNumero(), Conversor.aEntero(idRemoto, "ID remoto"));
    }

    public RespuestaPublicacion eliminar(Ticket t, String idRemoto) {
        return publicacionServicio.eliminar(t.getNumero(), Conversor.aEntero(idRemoto, "ID remoto"));
    }
}
