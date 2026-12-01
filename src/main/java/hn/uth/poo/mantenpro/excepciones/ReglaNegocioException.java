package hn.uth.poo.mantenpro.excepciones;

/** Se intentó una operación que viola una regla de negocio de MantenPro. */
public class ReglaNegocioException extends MantenProException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
