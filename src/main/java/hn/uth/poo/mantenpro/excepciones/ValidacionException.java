package hn.uth.poo.mantenpro.excepciones;

/** Dato inválido ingresado por el usuario (campo vacío, formato o rango incorrecto). */
public class ValidacionException extends MantenProException {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
