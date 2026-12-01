package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.excepciones.DatosException;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.Estacion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Acceso a la tabla estacion. Al cargar una estación también arma su Direccion,
 * su técnico responsable y la lista de equipos (agregación).
 */
public class EstacionDAO implements Repositorio<Estacion, String> {

    private final TecnicoDAO tecnicoDAO = new TecnicoDAO();

    @Override
    public void insertar(Estacion e) {
        String sql = "INSERT INTO estacion (codigo, nombre, latitud, longitud, ciudad, colonia, referencia, tecnico_codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getCodigo());
            llenarCampos(ps, e, 2);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Guardar estación");
        }
    }

    @Override
    public void actualizar(Estacion e) {
        String sql = "UPDATE estacion SET nombre = ?, latitud = ?, longitud = ?, ciudad = ?, colonia = ?, "
                + "referencia = ?, tecnico_codigo = ? WHERE codigo = ?";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenarCampos(ps, e, 1);
            ps.setString(8, e.getCodigo());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Actualizar estación");
        }
    }

    private void llenarCampos(PreparedStatement ps, Estacion e, int desde) throws SQLException {
        ps.setString(desde, e.getNombre());
        ps.setDouble(desde + 1, e.getLatitud());
        ps.setDouble(desde + 2, e.getLongitud());
        ps.setString(desde + 3, e.getDireccion().getCiudad());
        ps.setString(desde + 4, e.getDireccion().getColonia());
        ps.setString(desde + 5, e.getDireccion().getReferencia());
        ps.setString(desde + 6, e.getTecnico().getCodigo());
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM estacion WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Eliminar estación");
        }
    }

    @Override
    public Optional<Estacion> buscarPorId(String codigo) {
        return cargar(codigo).stream().findFirst();
    }

    @Override
    public List<Estacion> listar() {
        return cargar(null);
    }

    /** Cuenta estaciones donde el técnico es responsable (para no borrarlo). */
    public int contarPorTecnico(String tecnicoCodigo) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM estacion WHERE tecnico_codigo = ?")) {
            ps.setString(1, tecnicoCodigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Contar estaciones");
        }
    }

    /**
     * Carga una estación (codigo != null) o todas (codigo == null).
     * Usa Map para resolver técnicos y estaciones por su código.
     */
    private List<Estacion> cargar(String codigo) {
        Map<String, Tecnico> tecnicos = tecnicoDAO.listar().stream()
                .collect(Collectors.toMap(Tecnico::getCodigo, Function.identity()));
        Map<String, Estacion> estaciones = new LinkedHashMap<>();

        String sqlEst = "SELECT * FROM estacion" + (codigo != null ? " WHERE codigo = ?" : "") + " ORDER BY codigo";
        String sqlEq = "SELECT * FROM equipo" + (codigo != null ? " WHERE estacion_codigo = ?" : "") + " ORDER BY codigo";

        try (Connection con = ConexionSQLite.obtener()) {
            try (PreparedStatement ps = con.prepareStatement(sqlEst)) {
                if (codigo != null) ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Tecnico tecnico = tecnicos.get(rs.getString("tecnico_codigo"));
                        if (tecnico == null) {
                            throw new DatosException("La estación " + rs.getString("codigo") + " tiene un técnico inexistente.");
                        }
                        Estacion est = new Estacion(rs.getString("codigo"), rs.getString("nombre"),
                                rs.getDouble("latitud"), rs.getDouble("longitud"),
                                rs.getString("ciudad"), rs.getString("colonia"), rs.getString("referencia"), tecnico);
                        estaciones.put(est.getCodigo(), est);
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlEq)) {
                if (codigo != null) ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Estacion est = estaciones.get(rs.getString("estacion_codigo"));
                        if (est != null) {
                            Equipo equipo = EquipoDAO.mapearFila(rs);
                            est.agregarEquipo(equipo);
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Cargar estaciones");
        }
        return new ArrayList<>(estaciones.values());
    }
}
