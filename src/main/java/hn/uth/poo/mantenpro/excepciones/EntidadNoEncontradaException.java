package hn.uth.poo.mantenpro.excepciones;

/** Se buscó un registro que no existe. */
public class EntidadNoEncontradaException extends MantenProException {
    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }

    public EntidadNoEncontradaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
