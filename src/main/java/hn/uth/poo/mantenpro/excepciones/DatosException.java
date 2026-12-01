package hn.uth.poo.mantenpro.excepciones;

/** Error al acceder a la base de datos SQLite (envuelve SQLException). */
public class DatosException extends MantenProException {
    public DatosException(String mensaje) {
        super(mensaje);
    }

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
