package hn.uth.poo.mantenpro.integracion;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import hn.uth.poo.mantenpro.excepciones.IntegracionException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.channels.UnresolvedAddressException;
import java.time.Duration;
import java.util.Arrays;

/**
 * Base común de los clientes REST: un HttpClient con tiempo de espera y un ObjectMapper de Jackson.
 * Convierte cada problema de red o de HTTP en una IntegracionException con mensaje claro,
 * para que el módulo avise del problema y el resto del sistema siga funcionando.
 */
public abstract class ClienteHttp {

    protected static final Duration TIEMPO_ESPERA = Duration.ofSeconds(10);

    protected final HttpClient http;
    protected final ObjectMapper mapper;

    protected ClienteHttp() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(TIEMPO_ESPERA)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.mapper = crearMapper();
    }

    public static ObjectMapper crearMapper() {
        return new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Envía la solicitud y valida que el código HTTP sea uno de los esperados.
     * @return la respuesta con su cuerpo en texto
     */
    protected HttpResponse<String> enviar(HttpRequest request, int... codigosEsperados) {
        HttpResponse<String> respuesta;
        try {
            respuesta = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (HttpConnectTimeoutException e) {
            throw new IntegracionException("No se pudo conectar con el servicio a tiempo. Revise su conexión a Internet.", e);
        } catch (HttpTimeoutException e) {
            throw new IntegracionException("El servicio tardó más de " + TIEMPO_ESPERA.getSeconds()
                    + " segundos en responder (tiempo de espera agotado).", e);
        } catch (ConnectException | UnknownHostException | UnresolvedAddressException e) {
            throw new IntegracionException("Sin conexión a Internet o el servidor no está disponible.", e);
        } catch (IOException e) {
            if (e.getCause() instanceof UnresolvedAddressException || e.getCause() instanceof UnknownHostException) {
                throw new IntegracionException("Sin conexión a Internet o el servidor no está disponible.", e);
            }
            throw new IntegracionException("No se pudo comunicar con el servicio (" + e.getMessage()
                    + "). Revise su conexión a Internet e intente de nuevo.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IntegracionException("La consulta fue interrumpida.", e);
        }
        int codigo = respuesta.statusCode();
        boolean esperado = Arrays.stream(codigosEsperados).anyMatch(c -> c == codigo);
        if (!esperado) {
            throw new IntegracionException(describirCodigo(codigo));
        }
        return respuesta;
    }

    static String describirCodigo(int codigo) {
        switch (codigo) {
            case 400: return "El servicio rechazó la solicitud (HTTP 400: parámetros inválidos).";
            case 404: return "El recurso solicitado no existe (HTTP 404).";
            case 429: return "Demasiadas consultas al servicio (HTTP 429). Intente en unos minutos.";
            case 500:
            case 502:
            case 503: return "El servicio externo tiene problemas (HTTP " + codigo + "). Intente más tarde.";
            default: return "El servicio respondió con un código inesperado: HTTP " + codigo + ".";
        }
    }
}
