package hn.uth.poo.mantenpro;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.conexion.InicializadorBD;
import java.nio.file.Path;

/** Crea una base SQLite temporal y vacía para cada prueba (no toca mantenpro.db). */
public final class BaseDatosPrueba {

    private BaseDatosPrueba() {
    }

    public static void crear(Path carpeta, boolean conDatosEjemplo) {
        ConexionSQLite.configurarRuta(carpeta.resolve("prueba.db").toString());
        InicializadorBD.inicializar(conDatosEjemplo);
    }
}
