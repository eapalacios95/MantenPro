package hn.uth.poo.mantenpro.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import hn.uth.poo.mantenpro.excepciones.IntegracionException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Prueba los clientes REST contra un servidor HTTP local (incluido en el JDK),
 * así se verifican los códigos 201, 404 y la falta de conexión sin depender de Internet.
 */
class ClienteHttpTest {

    private HttpServer servidor;
    private String base;

    @BeforeEach
    void iniciarServidor() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/clima", ex -> responder(ex, 200,
                "{\"current\":{\"time\":\"2026-11-27T10:00\",\"temperature_2m\":27.5,\"precipitation\":0.0}}"));
        servidor.createContext("/no-existe", ex -> responder(ex, 404, "{}"));
        servidor.createContext("/posts", ex -> responder(ex, 201, "{\"id\":101,\"title\":\"ok\"}"));
        servidor.start();
        base = "http://127.0.0.1:" + servidor.getAddress().getPort();
    }

    @AfterEach
    void detenerServidor() {
        servidor.stop(0);
    }

    private static void responder(com.sun.net.httpserver.HttpExchange ex, int codigo, String cuerpo) throws IOException {
        byte[] datos = cuerpo.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(codigo, datos.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(datos);
        }
    }

    @Test
    @DisplayName("GET correcto (200) se convierte en objeto")
    void getCorrecto() {
        ClimaActual c = new ClienteClima(base + "/clima").consultar(15.5, -88.03);
        assertEquals(27.5, c.getTemperatura(), 0.001);
    }

    @Test
    @DisplayName("Un código 404 se informa con mensaje claro")
    void codigo404() {
        IntegracionException e = assertThrows(IntegracionException.class,
                () -> new ClienteClima(base + "/no-existe").consultar(15.5, -88.03));
        assertTrue(e.getMessage().contains("404"));
    }

    @Test
    @DisplayName("POST devuelve 201 y el id creado")
    void postDevuelve201() {
        InformeCierre informe = new InformeCierre();
        informe.title = "Informe";
        informe.body = "Prueba";
        RespuestaPublicacion r = new ClientePublicacion(base + "/posts").publicar(informe);
        assertEquals(201, r.getCodigoHttp());
        assertEquals(Integer.valueOf(101), r.getIdRemoto());
    }

    @Test
    @DisplayName("Sin conexión (servidor apagado) se lanza IntegracionException, no se cae el programa")
    void sinConexion() {
        String url = base + "/clima";
        servidor.stop(0);
        assertThrows(IntegracionException.class, () -> new ClienteClima(url).consultar(15.5, -88.03));
    }
}
