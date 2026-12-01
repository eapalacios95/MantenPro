package hn.uth.poo.mantenpro.modelo;

import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ticket de mantenimiento. Asociación con Equipo y Tecnico; COMPOSICIÓN con RegistroAtencion.
 * No tiene setter de estado: el estado solo cambia con iniciarAtencion() y cerrar(),
 * que respetan el flujo ABIERTO -> EN_PROCESO -> CERRADO.
 */
public class Ticket {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int numero;
    private final Equipo equipo;
    private Tecnico tecnico;
    private String descripcion;
    private Prioridad prioridad;
    private EstadoTicket estado;
    private final LocalDateTime fecha;
    private final List<RegistroAtencion> atenciones = new ArrayList<>();

    /** Crea un ticket nuevo: queda ABIERTO con la fecha actual. El número lo asigna la base de datos. */
    public Ticket(Equipo equipo, Tecnico tecnico, String descripcion, Prioridad prioridad) {
        this(0, equipo, tecnico, descripcion, prioridad, EstadoTicket.ABIERTO,
                LocalDateTime.now().withSecond(0).withNano(0), Collections.emptyList());
    }

    private Ticket(int numero, Equipo equipo, Tecnico tecnico, String descripcion, Prioridad prioridad,
                   EstadoTicket estado, LocalDateTime fecha, List<RegistroAtencion> atenciones) {
        this.numero = numero;
        this.equipo = Validaciones.requerido(equipo, "Equipo");
        setTecnico(tecnico);
        setDescripcion(descripcion);
        setPrioridad(prioridad);
        this.estado = Validaciones.requerido(estado, "Estado");
        this.fecha = Validaciones.requerido(fecha, "Fecha");
        this.atenciones.addAll(atenciones);
    }

    /** Reconstruye un ticket guardado en la base de datos (lo usa TicketDAO). */
    public static Ticket desdeBaseDatos(int numero, Equipo equipo, Tecnico tecnico, String descripcion,
                                        Prioridad prioridad, EstadoTicket estado, LocalDateTime fecha,
                                        List<RegistroAtencion> atenciones) {
        return new Ticket(numero, equipo, tecnico, descripcion, prioridad, estado, fecha, atenciones);
    }

    /** El número solo se asigna una vez, cuando la base de datos lo genera. */
    public void asignarNumero(int numero) {
        if (this.numero != 0) {
            throw new ReglaNegocioException("El ticket ya tiene número asignado.");
        }
        if (numero <= 0) {
            throw new ReglaNegocioException("Número de ticket inválido.");
        }
        this.numero = numero;
    }

    /** ABIERTO -> EN_PROCESO */
    public void iniciarAtencion() {
        cambiarEstado(EstadoTicket.EN_PROCESO);
    }

    /** Agrega una atención parcial; solo se permite mientras el ticket está EN_PROCESO. */
    public RegistroAtencion registrarAtencion(LocalDate fecha, String detalle, double horas, String repuestos) {
        if (estado != EstadoTicket.EN_PROCESO) {
            throw new ReglaNegocioException("Solo se registran atenciones en tickets EN_PROCESO. Estado actual: " + estado + ".");
        }
        RegistroAtencion registro = new RegistroAtencion(fecha, detalle, horas, repuestos);
        atenciones.add(registro);
        return registro;
    }

    /**
     * EN_PROCESO -> CERRADO. Registra la atención final y devuelve el equipo al estado operativo.
     * Devuelve el registro final para que la capa de datos lo guarde en la misma transacción.
     */
    public RegistroAtencion cerrar(String detalleFinal, double horas, String repuestos) {
        validarTransicion(EstadoTicket.CERRADO);
        RegistroAtencion registroFinal = new RegistroAtencion(LocalDate.now(), detalleFinal, horas, repuestos);
        atenciones.add(registroFinal);
        estado = EstadoTicket.CERRADO;
        equipo.marcarOperativo();
        return registroFinal;
    }

    private void cambiarEstado(EstadoTicket destino) {
        validarTransicion(destino);
        estado = destino;
    }

    /** Verifica (sin cambiar nada) si el ticket puede pasar al estado destino; si no, lanza la excepción. */
    public void verificarTransicion(EstadoTicket destino) {
        validarTransicion(Validaciones.requerido(destino, "Estado destino"));
    }

    private void validarTransicion(EstadoTicket destino) {
        if (estado == EstadoTicket.CERRADO) {
            throw new ReglaNegocioException("El ticket " + getNumeroFormateado() + " está CERRADO y ya no puede cambiar de estado.");
        }
        if (estado == destino) {
            throw new ReglaNegocioException("El ticket ya está en estado " + estado + ".");
        }
        if (!estado.puedeCambiarA(destino)) {
            throw new ReglaNegocioException("No se puede pasar de " + estado + " a " + destino
                    + ". El flujo es ABIERTO → EN_PROCESO → CERRADO.");
        }
    }

    /** El costo del ticket es el costo de mantenimiento del equipo (cálculo polimórfico). */
    public double getCosto() {
        return equipo.calcularCostoMantenimiento();
    }

    public double getHorasTotales() {
        return atenciones.stream().mapToDouble(RegistroAtencion::getHoras).sum();
    }

    public int getNumero() {
        return numero;
    }

    public String getNumeroFormateado() {
        return numero == 0 ? "TK-NUEVO" : String.format("TK-%04d", numero);
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    /** Reasignar técnico solo tiene sentido si el ticket no está cerrado. */
    public final void setTecnico(Tecnico tecnico) {
        if (estado == EstadoTicket.CERRADO) {
            throw new ReglaNegocioException("No se puede reasignar un ticket cerrado.");
        }
        this.tecnico = Validaciones.requerido(tecnico, "Técnico");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = Validaciones.texto(descripcion, "Descripción", 10, 500);
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public final void setPrioridad(Prioridad prioridad) {
        this.prioridad = Validaciones.requerido(prioridad, "Prioridad");
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<RegistroAtencion> getAtenciones() {
        return Collections.unmodifiableList(atenciones);
    }

    @Override
    public String toString() {
        return getNumeroFormateado() + " | " + equipo.getCodigo() + " | " + prioridad + " | " + estado;
    }
}
