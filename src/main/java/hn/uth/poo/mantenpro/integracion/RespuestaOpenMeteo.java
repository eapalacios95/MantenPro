package hn.uth.poo.mantenpro.integracion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Estructura del JSON que devuelve Open-Meteo. Jackson llena estos campos.
 * Ejemplo:
 * {"latitude":15.5,"longitude":-88.03,
 *  "current":{"time":"2026-11-27T14:00","temperature_2m":29.4,"precipitation":0.0}}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RespuestaOpenMeteo {

    @JsonProperty("latitude")
    public Double latitud;

    @JsonProperty("longitude")
    public Double longitud;

    @JsonProperty("current")
    public Actual actual;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Actual {
        @JsonProperty("time")
        public String hora;

        @JsonProperty("temperature_2m")
        public Double temperatura;

        @JsonProperty("precipitation")
        public Double precipitacion;
    }
}
