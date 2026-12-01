package hn.uth.poo.mantenpro.integracion;

/** Clima actual de una estación, ya convertido desde el JSON de Open-Meteo. */
public class ClimaActual {

    private final double temperatura;
    private final double precipitacion;
    private final String hora;

    public ClimaActual(double temperatura, double precipitacion, String hora) {
        this.temperatura = temperatura;
        this.precipitacion = precipitacion;
        this.hora = hora;
    }

    public double getTemperatura() {
        return temperatura;
    }

    /** Precipitación en milímetros. */
    public double getPrecipitacion() {
        return precipitacion;
    }

    public String getHora() {
        return hora;
    }

    /** Hay lluvia si la precipitación actual es mayor que cero. */
    public boolean hayLluvia() {
        return precipitacion > 0;
    }

    @Override
    public String toString() {
        return String.format("%.1f °C, %.1f mm (%s)", temperatura, precipitacion, hora);
    }
}
