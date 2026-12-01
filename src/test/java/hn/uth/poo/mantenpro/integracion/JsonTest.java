package hn.uth.poo.mantenpro.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import hn.uth.poo.mantenpro.excepciones.IntegracionException;
import hn.uth.poo.mantenpro.modelo.BombaCombustible;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Ticket;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Conversión de JSON con textos de ejemplo (sin Internet). */
class JsonTest {

    private static final String EJEMPLO_OPEN_METEO = "{\"latitude\":15.5,\"longitude\":-88.03,\"generationtime_ms\":0.02,"
            + "\"current_units\":{\"temperature_2m\":\"°C\",\"precipitation\":\"mm\"},"
            + "\"current\":{\"time\":\"2026-11-27T14:00\",\"interval\":900,\"temperature_2m\":29.4,\"precipitation\":1.2}}";

    @Test
    @DisplayName("Convierte la respuesta de Open-Meteo a ClimaActual y detecta lluvia")
    void convertirClima() {
        ClimaActual c = ClienteClima.convertir(EJEMPLO_OPEN_METEO);
        assertEquals(29.4, c.getTemperatura(), 0.001);
        assertEquals(1.2, c.getPrecipitacion(), 0.001);
        assertEquals("2026-11-27T14:00", c.getHora());
        assertTrue(c.hayLluvia());
    }

    @Test
    @DisplayName("Campos faltantes o JSON inválido producen IntegracionException")
    void jsonIncompletoOInvalido() {
        assertThrows(IntegracionException.class,
                () -> ClienteClima.convertir("{\"current\":{\"temperature_2m\":28.0}}"));
        assertThrows(IntegracionException.class, () -> ClienteClima.convertir("{\"latitude\":15.5}"));
        assertThrows(IntegracionException.class, () -> ClienteClima.convertir("<html>Error</html>"));
        assertThrows(IntegracionException.class, () -> ClienteClima.convertir(""));
    }

    @Test
    @DisplayName("El informe de cierre se convierte a JSON con los campos esperados")
    void informeCierreAJson() throws Exception {
        Tecnico tec = new Tecnico("TEC-001", "Carlos Mejía", "9876-5432");
        Estacion est = new Estacion("EST-01", "Atlántico Centro", 15.5, -88.03, "San Pedro Sula", "Col. Trejo", "", tec);
        BombaCombustible b = new BombaCombustible("EQ-0001", "Bomba", "Wayne", false, 100, 4, "Súper");
        est.agregarEquipo(b);
        Ticket t = new Ticket(b, tec, "La bomba no despacha", Prioridad.ALTA);
        t.iniciarAtencion();
        t.cerrar("Cambio de tarjeta de control", 2.5, "Tarjeta");

        String json = new ClientePublicacion().aJson(InformeCierre.desde(t));
        JsonNode nodo = ClienteHttp.crearMapper().readTree(json);
        assertEquals(1, nodo.get("userId").asInt());
        assertEquals("Informe de cierre TK-NUEVO", nodo.get("title").asText());
        assertEquals(2400.0, nodo.get("costoMantenimiento").asDouble(), 0.001);
        assertEquals(1, nodo.get("atenciones").size());
        assertFalse(nodo.has("id"));
    }
}
