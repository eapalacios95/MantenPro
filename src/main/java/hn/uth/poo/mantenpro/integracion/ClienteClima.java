package hn.uth.poo.mantenpro.integracion;

import com.fasterxml.jackson.core.JsonProcessingException;
import hn.uth.poo.mantenpro.excepciones.IntegracionException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;

/**
 * Consulta el clima actual en Open-Meteo con un GET.
 * URL: https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=temperature_2m,precipitation
 */
public class ClienteClima extends ClienteHttp {

    public static final String URL_BASE = "https://api.open-meteo.com/v1/forecast";

    private final String urlBase;

    public ClienteClima() {
        this(URL_BASE);
    }

    /** Permite cambiar la URL (por ejemplo, a un servidor local en las pruebas). */
    public ClienteClima(String urlBase) {
        this.urlBase = urlBase;
    }

    public static String construirUrl(String base, double latitud, double longitud) {
        return String.format(Locale.US, "%s?latitude=%.4f&longitude=%.4f&current=temperature_2m,precipitation",
                base, latitud, longitud);
    }

    public ClimaActual consultar(double latitud, double longitud) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(construirUrl(urlBase, latitud, longitud)))
                .timeout(TIEMPO_ESPERA)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> respuesta = enviar(request, 200);
        return convertir(respuesta.body());
    }

    /**
     * Convierte el texto JSON en un objeto ClimaActual y valida los campos obligatorios.
     * Es público y estático para poder probarlo sin Internet.
     */
    public static ClimaActual convertir(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IntegracionException("El servicio de clima devolvió una respuesta vacía.");
        }
        RespuestaOpenMeteo r;
        try {
            r = crearMapper().readValue(json, RespuestaOpenMeteo.class);
        } catch (JsonProcessingException e) {
            throw new IntegracionException("La respuesta del servicio de clima no es un JSON válido.", e);
        }
        if (r.actual == null) {
            throw new IntegracionException("La respuesta del clima no trae el bloque 'current'.");
        }
        if (r.actual.temperatura == null) {
            throw new IntegracionException("La respuesta del clima no trae el campo 'current.temperature_2m'.");
        }
        if (r.actual.precipitacion == null) {
            throw new IntegracionException("La respuesta del clima no trae el campo 'current.precipitation'.");
        }
        return new ClimaActual(r.actual.temperatura, r.actual.precipitacion, r.actual.hora == null ? "" : r.actual.hora);
    }
}
