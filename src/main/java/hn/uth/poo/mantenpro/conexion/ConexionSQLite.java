package hn.uth.poo.mantenpro.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.sqlite.SQLiteConfig;

/**
 * Entrega conexiones a la base SQLite con las llaves foráneas activadas
 * (en SQLite el PRAGMA foreign_keys se debe activar en cada conexión).
 * Por defecto el archivo es "mantenpro.db" en la carpeta donde se ejecuta el programa.
 */
public final class ConexionSQLite {

    private static String rutaArchivo = System.getProperty("mantenpro.db", "mantenpro.db");

    private ConexionSQLite() {
    }

    /** Permite cambiar el archivo de base de datos (lo usan las pruebas con una base temporal). */
    public static synchronized void configurarRuta(String ruta) {
        rutaArchivo = ruta;
    }

    public static synchronized String getRutaArchivo() {
        return rutaArchivo;
    }

    public static Connection obtener() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true); // PRAGMA foreign_keys = ON
        config.setBusyTimeout(5000);
        return DriverManager.getConnection("jdbc:sqlite:" + getRutaArchivo(), config.toProperties());
    }
}
