package hn.uth.poo.mantenpro.modelo;

import java.time.LocalDate;

/**
 * Registro de una atención realizada sobre un ticket.
 * Es PARTE de Ticket (composición): el ticket lo crea con registrarAtencion()/cerrar()
 * y no tiene sentido fuera de él. Es inmutable.
 */
public final class RegistroAtencion {

    private final LocalDate fecha;
    private final String detalle;
    private final double horas;
    private final String repuestos;

    public RegistroAtencion(LocalDate fecha, String detalle, double horas, String repuestos) {
        this.fecha = Validaciones.requerido(fecha, "Fecha de la atención");
        if (fecha.isAfter(LocalDate.now())) {
            throw new hn.uth.poo.mantenpro.excepciones.ValidacionException("La fecha de la atención no puede ser futura.");
        }
        this.detalle = Validaciones.texto(detalle, "Detalle de la atención", 5, 500);
        this.horas = Validaciones.rango(horas, "Horas trabajadas", 0.25, 24);
        this.repuestos = repuestos == null ? "" : repuestos.trim();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getDetalle() {
        return detalle;
    }

    public double getHoras() {
        return horas;
    }

    public String getRepuestos() {
        return repuestos;
    }

    @Override
    public String toString() {
        return fecha + " | " + horas + " h | " + detalle + (repuestos.isEmpty() ? "" : " | Repuestos: " + repuestos);
    }
}
