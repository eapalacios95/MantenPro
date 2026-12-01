package hn.uth.poo.mantenpro.conexion;

import hn.uth.poo.mantenpro.excepciones.DatosException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Crea las tablas al iniciar (si no existen) y carga los datos de ejemplo
 * cuando la base está vacía. Los scripts están en src/main/resources/db.
 */
public final class InicializadorBD {

    private InicializadorBD() {
    }

    public static void inicializar(boolean cargarDatosEjemplo) {
        try (Connection con = ConexionSQLite.obtener()) {
            ejecutarScript(con, "/db/schema.sql");
            if (cargarDatosEjemplo && estaVacia(con)) {
                con.setAutoCommit(false);
                try {
                    ejecutarScript(con, "/db/datos.sql");
                    con.commit();
                } catch (SQLException e) {
                    con.rollback();
                    throw e;
                } finally {
                    con.setAutoCommit(true);
                }
            }
        } catch (SQLException | IOException e) {
            throw new DatosException("No se pudo inicializar la base de datos: " + e.getMessage(), e);
        }
    }

    private static boolean estaVacia(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM tecnico")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void ejecutarScript(Connection con, String recurso) throws IOException, SQLException {
        try (Statement st = con.createStatement()) {
            for (String sentencia : leerSentencias(recurso)) {
                st.execute(sentencia);
            }
        }
    }

    /** Lee el script, quita comentarios "--" y lo separa por punto y coma. */
    static List<String> leerSentencias(String recurso) throws IOException {
        InputStream in = InicializadorBD.class.getResourceAsStream(recurso);
        if (in == null) {
            throw new IOException("No se encontró el recurso " + recurso);
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().startsWith("--")) {
                    sb.append(linea).append('\n');
                }
            }
        }
        List<String> sentencias = new ArrayList<>();
        for (String s : sb.toString().split(";")) {
            if (!s.trim().isEmpty()) {
                sentencias.add(s.trim());
            }
        }
        return sentencias;
    }
}
