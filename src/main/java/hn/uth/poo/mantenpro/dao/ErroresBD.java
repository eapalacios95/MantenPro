package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.excepciones.DatosException;
import java.sql.SQLException;

/** Convierte SQLException en mensajes entendibles para el usuario. */
final class ErroresBD {

    private ErroresBD() {
    }

    static DatosException traducir(SQLException e, String operacion) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("UNIQUE") || msg.contains("PRIMARYKEY")) {
            return new DatosException(operacion + ": ya existe un registro con ese código.", e);
        }
        if (msg.contains("FOREIGN KEY") || msg.contains("FOREIGNKEY")) {
            return new DatosException(operacion + ": el registro está relacionado con otros datos (llave foránea).", e);
        }
        if (msg.contains("CHECK")) {
            return new DatosException(operacion + ": un valor no cumple las restricciones de la base de datos.", e);
        }
        return new DatosException(operacion + ": error de base de datos (" + msg + ").", e);
    }
}
