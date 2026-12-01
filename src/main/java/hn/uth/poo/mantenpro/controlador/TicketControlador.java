package hn.uth.poo.mantenpro.controlador;

import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.EstadoTicket;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Ticket;
import hn.uth.poo.mantenpro.servicio.EquipoServicio;
import hn.uth.poo.mantenpro.servicio.EstacionServicio;
import hn.uth.poo.mantenpro.servicio.TecnicoServicio;
import hn.uth.poo.mantenpro.servicio.TicketServicio;
import java.util.List;
import java.util.Map;

/** Intermediario entre las ventanas de tickets y el servicio. */
public class TicketControlador {

    private final TicketServicio servicio = new TicketServicio();
    private final EquipoServicio equipoServicio = new EquipoServicio();
    private final TecnicoServicio tecnicoServicio = new TecnicoServicio();
    private final EstacionServicio estacionServicio = new EstacionServicio();

    public List<Ticket> filtrar(EstadoTicket estado, Prioridad prioridad, Estacion estacion) {
        return servicio.filtrar(estado, prioridad, estacion == null ? null : estacion.getCodigo());
    }

    public Map<EstadoTicket, Long> resumen(List<Ticket> tickets) {
        return servicio.resumenPorEstado(tickets);
    }

    public double costoTotal(List<Ticket> tickets) {
        return servicio.costoTotal(tickets);
    }

    public Ticket buscar(int numero) {
        return servicio.buscar(numero);
    }

    public List<Equipo> equipos() {
        return equipoServicio.listar();
    }

    public List<Tecnico> tecnicos() {
        return tecnicoServicio.listar();
    }

    public List<Estacion> estaciones() {
        return estacionServicio.listar();
    }

    public Ticket crear(Equipo equipo, Tecnico tecnico, String descripcion, Prioridad prioridad) {
        if (equipo == null) throw new ValidacionException("Debe seleccionar el equipo.");
        if (tecnico == null) throw new ValidacionException("Debe seleccionar el técnico.");
        if (prioridad == null) throw new ValidacionException("Debe seleccionar la prioridad.");
        return servicio.crear(equipo.getCodigo(), tecnico.getCodigo(), descripcion, prioridad);
    }

    public void verificarTransicion(int numero, EstadoTicket destino) {
        servicio.verificarTransicion(numero, destino);
    }

    public Ticket iniciarAtencion(int numero) {
        return servicio.iniciarAtencion(numero);
    }

    public void registrarAtencion(int numero, String detalle, String horas, String repuestos) {
        servicio.registrarAtencion(numero, detalle, Conversor.aDouble(horas, "Horas trabajadas"), repuestos);
    }

    public Ticket cerrar(int numero, String detalle, String horas, String repuestos) {
        return servicio.cerrar(numero, detalle, Conversor.aDouble(horas, "Horas trabajadas"), repuestos);
    }

    public Ticket reasignar(int numero, Tecnico tecnico) {
        if (tecnico == null) throw new ValidacionException("Debe seleccionar el técnico.");
        return servicio.reasignar(numero, tecnico.getCodigo());
    }
}
