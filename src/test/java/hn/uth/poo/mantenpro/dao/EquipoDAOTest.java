package hn.uth.poo.mantenpro.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hn.uth.poo.mantenpro.BaseDatosPrueba;
import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.excepciones.DatosException;
import hn.uth.poo.mantenpro.modelo.Compresor;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.GeneradorElectrico;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** CRUD de EquipoDAO sobre una base SQLite temporal. */
class EquipoDAOTest {

    @TempDir
    Path carpeta;

    private final EquipoDAO dao = new EquipoDAO();
    private Estacion estacion;

    @BeforeEach
    void preparar() {
        BaseDatosPrueba.crear(carpeta, false);
        Tecnico t = new Tecnico("TEC-001", "Carlos Mejía", "9876-5432");
        new TecnicoDAO().insertar(t);
        estacion = new Estacion("EST-01", "Atlántico Centro", 15.5, -88.03, "San Pedro Sula", "Col. Trejo", "", t);
        new EstacionDAO().insertar(estacion);
    }

    @Test
    @DisplayName("Insertar, leer (subclase correcta), actualizar y eliminar")
    void crudCompleto() {
        Compresor c = new Compresor("EQ-0001", "Compresor", "Campbell", true, 1000, 175);
        estacion.agregarEquipo(c);
        dao.insertar(c);

        Equipo leido = dao.buscarPorId("EQ-0001").orElseThrow(AssertionError::new);
        assertTrue(leido instanceof Compresor);
        assertEquals(175, ((Compresor) leido).getPresionMaximaPsi());
        assertEquals("EST-01", leido.getEstacion().getCodigo());
        assertEquals(3000.0, leido.calcularCostoMantenimiento(), 0.001);

        c.setHorasUso(6000);
        c.marcarFueraDeServicio();
        dao.actualizar(c);
        Equipo actualizado = dao.buscarPorId("EQ-0001").orElseThrow(AssertionError::new);
        assertEquals(6000, actualizado.getHorasUso());
        assertFalse(actualizado.isOperativo());

        dao.eliminar("EQ-0001");
        assertFalse(dao.existe("EQ-0001"));
    }

    @Test
    @DisplayName("La llave primaria impide códigos repetidos")
    void codigoDuplicado() {
        GeneradorElectrico g = new GeneradorElectrico("EQ-0002", "Generador", "Kohler", true, 0, 45);
        estacion.agregarEquipo(g);
        dao.insertar(g);
        assertThrows(DatosException.class, () -> dao.insertar(g));
        assertEquals(1, dao.listar().size());
    }

    @Test
    @DisplayName("PRAGMA foreign_keys está activo: no se acepta un equipo de una estación inexistente")
    void llavesForaneasActivas() throws SQLException {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO equipo (codigo, nombre, marca, tipo, estacion_codigo) VALUES ('EQ-0099','X','Y','COMPRESOR','EST-99')")) {
            assertThrows(SQLException.class, ps::executeUpdate);
        }
    }
}
