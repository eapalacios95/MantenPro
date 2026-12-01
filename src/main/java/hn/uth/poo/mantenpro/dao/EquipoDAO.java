package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.excepciones.DatosException;
import hn.uth.poo.mantenpro.excepciones.ValidacionException;
import hn.uth.poo.mantenpro.modelo.BombaCombustible;
import hn.uth.poo.mantenpro.modelo.Compresor;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.GeneradorElectrico;
import hn.uth.poo.mantenpro.modelo.TipoEquipo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Acceso a la tabla equipo. Toda la jerarquía se guarda en una sola tabla
 * (columna "tipo" + columnas propias de cada subclase).
 */
public class EquipoDAO implements Repositorio<Equipo, String> {

    private final EstacionDAO estacionDAO = new EstacionDAO();

    @Override
    public void insertar(Equipo e) {
        String sql = "INSERT INTO equipo (nombre, marca, tipo, operativo, horas_uso, estacion_codigo, "
                + "mangueras, tipo_combustible, presion_psi, potencia_kw, codigo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        ejecutarEscritura(sql, e, "Guardar equipo");
    }

    @Override
    public void actualizar(Equipo e) {
        String sql = "UPDATE equipo SET nombre = ?, marca = ?, tipo = ?, operativo = ?, horas_uso = ?, estacion_codigo = ?, "
                + "mangueras = ?, tipo_combustible = ?, presion_psi = ?, potencia_kw = ? WHERE codigo = ?";
        ejecutarEscritura(sql, e, "Actualizar equipo");
    }

    private void ejecutarEscritura(String sql, Equipo e, String operacion) {
        if (e.getEstacion() == null) {
            throw new ValidacionException("El equipo debe pertenecer a una estación.");
        }
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getMarca());
            ps.setString(3, e.getTipo().name());
            ps.setInt(4, e.isOperativo() ? 1 : 0);
            ps.setInt(5, e.getHorasUso());
            ps.setString(6, e.getEstacion().getCodigo());
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.REAL);
            // Columnas propias de cada subclase. Aquí sí se necesita el tipo concreto
            // porque cada subclase guarda columnas distintas (no afecta al cálculo de costos).
            switch (e.getTipo()) {
                case BOMBA_COMBUSTIBLE:
                    BombaCombustible b = (BombaCombustible) e;
                    ps.setInt(7, b.getNumeroMangueras());
                    ps.setString(8, b.getTipoCombustible());
                    break;
                case COMPRESOR:
                    ps.setInt(9, ((Compresor) e).getPresionMaximaPsi());
                    break;
                case GENERADOR_ELECTRICO:
                    ps.setDouble(10, ((GeneradorElectrico) e).getPotenciaKw());
                    break;
                default:
                    break;
            }
            ps.setString(11, e.getCodigo());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, operacion);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM equipo WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Eliminar equipo");
        }
    }

    /** Busca el equipo ya unido a su estación. */
    @Override
    public Optional<Equipo> buscarPorId(String codigo) {
        String estacionCodigo;
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT estacion_codigo FROM equipo WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                estacionCodigo = rs.getString(1);
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Buscar equipo");
        }
        return estacionDAO.buscarPorId(estacionCodigo)
                .flatMap(est -> est.getEquipos().stream().filter(eq -> eq.getCodigo().equals(codigo)).findFirst());
    }

    /** Todos los equipos, cada uno con su estación. */
    @Override
    public List<Equipo> listar() {
        return estacionDAO.listar().stream()
                .flatMap(est -> est.getEquipos().stream())
                .sorted(Comparator.comparing(Equipo::getCodigo))
                .collect(Collectors.toList());
    }

    /** Actualiza solo el estado operativo usando una conexión existente (para transacciones). */
    static void actualizarOperativo(Connection con, String codigo, boolean operativo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE equipo SET operativo = ? WHERE codigo = ?")) {
            ps.setInt(1, operativo ? 1 : 0);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }

    /** Convierte una fila de la tabla equipo en la subclase correcta. */
    static Equipo mapearFila(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String marca = rs.getString("marca");
        boolean operativo = rs.getInt("operativo") == 1;
        int horas = rs.getInt("horas_uso");
        TipoEquipo tipo;
        try {
            tipo = TipoEquipo.valueOf(rs.getString("tipo"));
        } catch (IllegalArgumentException ex) {
            throw new DatosException("Tipo de equipo desconocido en la base: " + rs.getString("tipo"));
        }
        switch (tipo) {
            case BOMBA_COMBUSTIBLE:
                return new BombaCombustible(codigo, nombre, marca, operativo, horas,
                        rs.getInt("mangueras"), rs.getString("tipo_combustible"));
            case COMPRESOR:
                return new Compresor(codigo, nombre, marca, operativo, horas, rs.getInt("presion_psi"));
            default:
                return new GeneradorElectrico(codigo, nombre, marca, operativo, horas, rs.getDouble("potencia_kw"));
        }
    }
}
