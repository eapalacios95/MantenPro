package hn.uth.poo.mantenpro.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hn.uth.poo.mantenpro.BaseDatosPrueba;
import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.BombaCombustible;
import hn.uth.poo.mantenpro.modelo.EstadoTicket;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Reglas de negocio obligatorias, probadas contra una base SQLite temporal. */
class ReglasNegocioTest {

    @TempDir
    Path carpeta;

    private TicketServicio tickets;
    private EquipoServicio equipos;
    private EstacionServicio estaciones;

    @BeforeEach
    void preparar() {
        BaseDatosPrueba.crear(carpeta, false);
        new TecnicoServicio().crear("TEC-001", "Carlos Mejía", "9876-5432");
        estaciones = new EstacionServicio();
        estaciones.crear("EST-01", "Atlántico Centro", 15.50, -88.03, "San Pedro Sula", "Col. Trejo", "", "TEC-001");
        equipos = new EquipoServicio();
        for (int i = 1; i <= 6; i++) {
            equipos.crear(new BombaCombustible("EQ-000" + i, "Bomba " + i, "Wayne", true, 100, 2, "Regular"), "EST-01");
        }
        tickets = new TicketServicio();
    }

    @Test
    @DisplayName("Regla 2: un técnico no puede tener más de 5 tickets EN_PROCESO")
    void maximoCincoEnProceso() {
        for (int i = 1; i <= 6; i++) {
            tickets.crear("EQ-000" + i, "TEC-001", "Falla de prueba número " + i, Prioridad.BAJA);
        }
        for (int numero = 1; numero <= 5; numero++) {
            tickets.iniciarAtencion(numero);
        }
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class, () -> tickets.iniciarAtencion(6));
        assertTrue(e.getMessage().contains("máximo 5"));
        assertEquals(EstadoTicket.ABIERTO, tickets.buscar(6).getEstado());
    }

    @Test
    @DisplayName("Regla 3: un ticket ALTA deja el equipo fuera de servicio (y queda guardado)")
    void altaDejaEquipoFueraDeServicio() {
        tickets.crear("EQ-0001", "TEC-001", "Fuga de combustible grave", Prioridad.ALTA);
        assertFalse(equipos.buscar("EQ-0001").isOperativo());
        tickets.crear("EQ-0002", "TEC-001", "Revisión de rutina mensual", Prioridad.BAJA);
        assertTrue(equipos.buscar("EQ-0002").isOperativo());
    }

    @Test
    @DisplayName("Regla 4: no se elimina una estación ni un equipo con tickets abiertos")
    void noEliminarConTicketsAbiertos() {
        tickets.crear("EQ-0001", "TEC-001", "Pantalla de la bomba apagada", Prioridad.MEDIA);
        assertThrows(ReglaNegocioException.class, () -> estaciones.eliminar("EST-01"));
        assertThrows(ReglaNegocioException.class, () -> equipos.eliminar("EQ-0001"));
        equipos.eliminar("EQ-0006"); // sin tickets: sí se puede
        assertEquals(5, equipos.listar().size());
    }

    @Test
    @DisplayName("Transacción al cerrar: guarda la atención final, cierra y devuelve el equipo a operativo")
    void cerrarTicketConTransaccion() {
        Ticket t = tickets.crear("EQ-0001", "TEC-001", "Fuga de combustible grave", Prioridad.ALTA);
        tickets.iniciarAtencion(t.getNumero());
        tickets.registrarAtencion(t.getNumero(), "Diagnóstico de la fuga", 1, "");
        tickets.cerrar(t.getNumero(), "Cambio de empaque y prueba", 2, "Empaque");

        Ticket guardado = tickets.buscar(t.getNumero()); // se relee desde SQLite
        assertEquals(EstadoTicket.CERRADO, guardado.getEstado());
        assertEquals(2, guardado.getAtenciones().size());
        assertTrue(equipos.buscar("EQ-0001").isOperativo());
        assertThrows(ReglaNegocioException.class, () -> tickets.verificarTransicion(t.getNumero(), EstadoTicket.ABIERTO));
    }

    @Test
    @DisplayName("Un código de equipo repetido se rechaza")
    void codigoEquipoRepetido() {
        assertThrows(ValidacionException.class, () ->
                equipos.crear(new BombaCombustible("EQ-0001", "Otra bomba", "Tokheim", true, 0, 2, "Diésel"), "EST-01"));
    }

    @Test
    @DisplayName("Filtros con streams por estado, prioridad y estación")
    void filtros() {
        tickets.crear("EQ-0001", "TEC-001", "Falla en el display", Prioridad.ALTA);
        tickets.crear("EQ-0002", "TEC-001", "Falla en la manguera", Prioridad.BAJA);
        tickets.iniciarAtencion(2);
        assertEquals(1, tickets.filtrar(EstadoTicket.ABIERTO, null, null).size());
        assertEquals(1, tickets.filtrar(null, Prioridad.BAJA, "EST-01").size());
        assertEquals(0, tickets.filtrar(null, null, "EST-99").size());
        assertEquals(4200.0, tickets.costoTotal(tickets.listar()), 0.001);
    }
}
