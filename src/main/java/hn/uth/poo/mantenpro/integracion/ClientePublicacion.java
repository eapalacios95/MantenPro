package hn.uth.poo.mantenpro.integracion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import hn.uth.poo.mantenpro.excepciones.IntegracionException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Publica informes de cierre en JSONPlaceholder (https://jsonplaceholder.typicode.com/posts).
 * POST crea (responde 201), PUT reemplaza (200) y DELETE elimina (200).
 * JSONPlaceholder responde como un servidor real pero NO guarda los datos.
 */
public class ClientePublicacion extends ClienteHttp {

    public static final String URL_BASE = "https://jsonplaceholder.typicode.com/posts";

    private final String urlBase;

    public ClientePublicacion() {
        this(URL_BASE);
    }

    public ClientePublicacion(String urlBase) {
        this.urlBase = urlBase;
    }

    public String aJson(InformeCierre informe) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(informe);
        } catch (JsonProcessingException e) {
            throw new IntegracionException("No se pudo convertir el informe a JSON.", e);
        }
    }

    public RespuestaPublicacion publicar(InformeCierre informe) {
        HttpRequest req = base(urlBase).POST(HttpRequest.BodyPublishers.ofString(aJson(informe))).build();
        return procesar("POST", enviar(req, 201));
    }

    public RespuestaPublicacion actualizar(int idRemoto, InformeCierre informe) {
        HttpRequest req = base(urlBase + "/" + idRemoto).PUT(HttpRequest.BodyPublishers.ofString(aJson(informe))).build();
        return procesar("PUT", enviar(req, 200));
    }

    public RespuestaPublicacion eliminar(int idRemoto) {
        HttpRequest req = base(urlBase + "/" + idRemoto).DELETE().build();
        return procesar("DELETE", enviar(req, 200, 204));
    }

    private HttpRequest.Builder base(String url) {
        return HttpRequest.newBuilder(URI.create(url))
                .timeout(TIEMPO_ESPERA)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json");
    }

    private RespuestaPublicacion procesar(String metodo, HttpResponse<String> r) {
        Integer id = null;
        String cuerpo = r.body() == null ? "" : r.body();
        if (!cuerpo.isBlank()) {
            try {
                JsonNode nodo = mapper.readTree(cuerpo);
                if (nodo.hasNonNull("id")) {
                    id = nodo.get("id").asInt();
                }
                cuerpo = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(nodo);
            } catch (JsonProcessingException e) {
                throw new IntegracionException("El servidor respondió HTTP " + r.statusCode()
                        + " pero el cuerpo no es un JSON válido.", e);
            }
        }
        if ("POST".equals(metodo) && id == null) {
            throw new IntegracionException("La respuesta del POST no trae el campo 'id'.");
        }
        return new RespuestaPublicacion(metodo, r.statusCode(), id, cuerpo);
    }
}
