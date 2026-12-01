package hn.uth.poo.mantenpro.excepciones;

/**
 * Excepción base del sistema. Todas las excepciones propias heredan de ella,
 * así la vista puede capturarlas en un solo lugar y mostrar el mensaje.
 * Es no verificada (RuntimeException) para no obligar a declarar throws en cada capa.
 */
public class MantenProException extends RuntimeException {
    public MantenProException(String mensaje) {
        super(mensaje);
    }

    public MantenProException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
