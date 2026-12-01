package hn.uth.poo.mantenpro.excepciones;

/** Error al consumir un servicio REST externo (sin Internet, timeout, código HTTP, JSON inválido). */
public class IntegracionException extends MantenProException {
    public IntegracionException(String mensaje) {
        super(mensaje);
    }

    public IntegracionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
