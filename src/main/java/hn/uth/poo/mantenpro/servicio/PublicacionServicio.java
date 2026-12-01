package hn.uth.poo.mantenpro.servicio;

import hn.uth.poo.mantenpro.dao.PublicacionDAO;
import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.integracion.ClientePublicacion;
import hn.uth.poo.mantenpro.integracion.InformeCierre;
import hn.uth.poo.mantenpro.integracion.RespuestaPublicacion;
import hn.uth.poo.mantenpro.modelo.EstadoTicket;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.util.List;
import java.util.stream.Collectors;

/** Publica el informe de cierre de un ticket en JSONPlaceholder (POST, PUT y DELETE). */
public class PublicacionServicio {

    private final ClientePublicacion cliente;
    private final TicketServicio ticketServicio;
    private final PublicacionDAO publicacionDAO;

    public PublicacionServicio() {
        this(new ClientePublicacion(), new TicketServicio(), new PublicacionDAO());
    }

    public PublicacionServicio(ClientePublicacion cliente, TicketServicio ticketServicio, PublicacionDAO publicacionDAO) {
        this.cliente = cliente;
        this.ticketServicio = ticketServicio;
        this.publicacionDAO = publicacionDAO;
    }

    public List<Ticket> ticketsCerrados() {
        return ticketServicio.listar().stream()
                .filter(t -> t.getEstado() == EstadoTicket.CERRADO)
                .collect(Collectors.toList());
    }

    /** Solo se genera informe de tickets CERRADOS. */
    public InformeCierre generarInforme(int numero) {
        Ticket t = ticketServicio.buscar(numero);
        if (t.getEstado() != EstadoTicket.CERRADO) {
            throw new ReglaNegocioException("Solo se publica el informe de tickets CERRADOS. "
                    + t.getNumeroFormateado() + " está " + t.getEstado() + ".");
        }
        return InformeCierre.desde(t);
    }

    public String vistaPreviaJson(int numero) {
        return cliente.aJson(generarInforme(numero));
    }

    public RespuestaPublicacion publicar(int numero) {
        RespuestaPublicacion r = cliente.publicar(generarInforme(numero));
        publicacionDAO.registrar(numero, r);
        return r;
    }

    public RespuestaPublicacion actualizar(int numero, int idRemoto) {
        RespuestaPublicacion r = cliente.actualizar(idRemoto, generarInforme(numero));
        publicacionDAO.registrar(numero, r);
        return r;
    }

    public RespuestaPublicacion eliminar(int numero, int idRemoto) {
        generarInforme(numero); // valida que el ticket exista y esté cerrado
        RespuestaPublicacion r = cliente.eliminar(idRemoto);
        publicacionDAO.registrar(numero, r);
        return r;
    }
}
