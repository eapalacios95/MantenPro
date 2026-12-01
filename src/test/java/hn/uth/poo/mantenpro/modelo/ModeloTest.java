package hn.uth.poo.mantenpro.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hn.uth.poo.mantenpro.excepciones.ReglaNegocioException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas del modelo: costos polimórficos, validaciones y flujo de estados. */
class ModeloTest {

    private final Tecnico tecnico = new Tecnico("TEC-001", "Carlos Mejía", "9876-5432");
    private final Estacion estacion = new Estacion("EST-01", "Atlántico Centro", 15.50, -88.03,
            "San Pedro Sula", "Col. Trejo", "", tecnico);

    private BombaCombustible bomba() {
        BombaCombustible b = new BombaCombustible("EQ-0001", "Bomba isla 1", "Wayne", true, 3200, 4, "Súper");
        estacion.agregarEquipo(b);
        return b;
    }

    @Test
    @DisplayName("Bomba: 1,800 + 150 por manguera, con 10 % extra si pasa de 5,000 horas")
    void costoBomba() {
        assertEquals(2400.0, bomba().calcularCostoMantenimiento(), 0.001);
        assertEquals(2970.0, new BombaCombustible("EQ-0002", "Bomba 2", "Gilbarco", true, 6100, 6, "Diésel")
                .calcularCostoMantenimiento(), 0.001);
    }

    @Test
    @DisplayName("Compresor: 2,500 + 500 si supera 150 PSI")
    void costoCompresor() {
        assertEquals(2500.0, new Compresor("EQ-0003", "Compresor", "Campbell", true, 1500, 150).calcularCostoMantenimiento(), 0.001);
        assertEquals(3300.0, new Compresor("EQ-0005", "Compresor", "Ingersoll", true, 5400, 175).calcularCostoMantenimiento(), 0.001);
    }

    @Test
    @DisplayName("Generador: 3,200 + 20 por kW")
    void costoGenerador() {
        assertEquals(5200.0, new GeneradorElectrico("EQ-0009", "Generador", "Cummins", true, 2500, 100).calcularCostoMantenimiento(), 0.001);
        assertEquals(4840.0, new GeneradorElectrico("EQ-0007", "Generador", "CAT", true, 7200, 60).calcularCostoMantenimiento(), 0.001);
    }

    @Test
    @DisplayName("Polimorfismo: se suma una lista de Mantenible sin preguntar el tipo")
    void polimorfismoListaMantenible() {
        List<Mantenible> equipos = Arrays.asList(
                new BombaCombustible("EQ-0001", "Bomba", "Wayne", true, 100, 2, "Regular"),       // 2,100
                new Compresor("EQ-0002", "Compresor", "Campbell", true, 100, 120),                  // 2,500
                new GeneradorElectrico("EQ-0003", "Generador", "Kohler", true, 100, 45));           // 4,100
        double total = equipos.stream().mapToDouble(Mantenible::calcularCostoMantenimiento).sum();
        assertEquals(8700.0, total, 0.001);
    }

    @Test
    @DisplayName("Una descripción de menos de 10 caracteres se rechaza")
    void descripcionCortaRechazada() {
        assertThrows(ValidacionException.class, () -> new Ticket(bomba(), tecnico, "Falla", Prioridad.BAJA));
    }

    @Test
    @DisplayName("Un ticket no pasa de ABIERTO a CERRADO sin estar EN_PROCESO")
    void abiertoACerradoRechazado() {
        Ticket t = new Ticket(bomba(), tecnico, "La bomba no despacha", Prioridad.MEDIA);
        assertThrows(ReglaNegocioException.class, () -> t.cerrar("Reparada", 1, ""));
        assertEquals(EstadoTicket.ABIERTO, t.getEstado());
    }

    @Test
    @DisplayName("Un ticket CERRADO no cambia de estado (no se puede reabrir)")
    void cerradoNoCambia() {
        Ticket t = new Ticket(bomba(), tecnico, "La bomba no despacha", Prioridad.MEDIA);
        t.iniciarAtencion();
        t.cerrar("Se cambió el filtro", 1.5, "Filtro");
        assertEquals(EstadoTicket.CERRADO, t.getEstado());
        assertThrows(ReglaNegocioException.class, () -> t.verificarTransicion(EstadoTicket.ABIERTO));
        assertThrows(ReglaNegocioException.class, t::iniciarAtencion);
    }

    @Test
    @DisplayName("Al cerrar, el equipo vuelve a estar operativo y se guarda la atención final")
    void cerrarDevuelveEquipoOperativo() {
        BombaCombustible b = bomba();
        b.marcarFueraDeServicio();
        Ticket t = new Ticket(b, tecnico, "La bomba no despacha", Prioridad.ALTA);
        t.iniciarAtencion();
        t.registrarAtencion(java.time.LocalDate.now(), "Diagnóstico inicial", 1, "");
        t.cerrar("Reparación final", 2, "");
        assertTrue(b.isOperativo());
        assertEquals(2, t.getAtenciones().size());
        assertEquals(3.0, t.getHorasTotales(), 0.001);
    }

    @Test
    @DisplayName("Los setters validan: latitud fuera de Honduras y teléfono inválido")
    void settersValidan() {
        assertThrows(ValidacionException.class, () -> estacion.setLatitud(40.0));
        assertThrows(ValidacionException.class, () -> tecnico.setTelefono("12345"));
        assertThrows(ValidacionException.class, () -> new Tecnico("X1", "Nombre", "9876-5432"));
        assertFalse(estacion.getLatitud() == 40.0);
    }

    @Test
    @DisplayName("Composición y agregación: la estación conoce sus equipos y la dirección vive dentro de ella")
    void relaciones() {
        BombaCombustible b = bomba();
        assertEquals(estacion, b.getEstacion());
        assertTrue(estacion.getEquipos().contains(b));
        assertThrows(UnsupportedOperationException.class, () -> estacion.getEquipos().clear());
        assertEquals("San Pedro Sula", estacion.getDireccion().getCiudad());
    }
}
