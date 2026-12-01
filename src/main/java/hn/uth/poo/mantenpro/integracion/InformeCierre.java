package hn.uth.poo.mantenpro.integracion;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Informe de cierre de un ticket que se envía en JSON.
 * title, body y userId son los campos que espera JSONPlaceholder; el resto es el detalle del ticket.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"userId", "title", "body", "ticket", "estacion", "equipo", "tipoEquipo", "tecnico",
        "prioridad", "fechaApertura", "fechaCierre", "horasTotales", "costoMantenimiento", "atenciones"})
public class InformeCierre {

    public int userId = 1;
    public String title;
    public String body;
    public String ticket;
    public String estacion;
    public String equipo;
    public String tipoEquipo;
    public String tecnico;
    public String prioridad;
    public String fechaApertura;
    public String fechaCierre;
    public double horasTotales;
    public double costoMantenimiento;
    public List<String> atenciones;

    public InformeCierre() {
        // requerido por Jackson
    }

    public static InformeCierre desde(Ticket t) {
        InformeCierre i = new InformeCierre();
        i.ticket = t.getNumeroFormateado();
        i.title = "Informe de cierre " + i.ticket;
        i.body = t.getDescripcion();
        i.estacion = t.getEquipo().getEstacion() == null ? null : t.getEquipo().getEstacion().toString();
        i.equipo = t.getEquipo().getCodigo() + " - " + t.getEquipo().getNombre();
        i.tipoEquipo = t.getEquipo().getTipo().getDescripcion();
        i.tecnico = t.getTecnico().toString();
        i.prioridad = t.getPrioridad().name();
        i.fechaApertura = t.getFecha().format(Ticket.FORMATO_FECHA);
        i.fechaCierre = t.getAtenciones().isEmpty()
                ? LocalDate.now().toString()
                : t.getAtenciones().get(t.getAtenciones().size() - 1).getFecha().toString();
        i.horasTotales = t.getHorasTotales();
        i.costoMantenimiento = Math.round(t.getCosto() * 100) / 100.0;
        i.atenciones = t.getAtenciones().stream().map(Object::toString).collect(Collectors.toList());
        return i;
    }
}
