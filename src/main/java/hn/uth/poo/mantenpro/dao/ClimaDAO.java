package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.integracion.ClimaActual;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Guarda en SQLite el historial de consultas de clima de cada estación. */
public class ClimaDAO {

    public void guardar(String estacionCodigo, ClimaActual clima) {
        String sql = "INSERT INTO consulta_clima (estacion_codigo, fecha_consulta, hora_api, temperatura, precipitacion) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estacionCodigo);
            ps.setString(2, LocalDateTime.now().withNano(0).toString());
            ps.setString(3, clima.getHora());
            ps.setDouble(4, clima.getTemperatura());
            ps.setDouble(5, clima.getPrecipitacion());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Guardar consulta de clima");
        }
    }

    /** Últimas consultas guardadas de una estación (la hora es la que reportó la API). */
    public List<ClimaActual> listarUltimas(String estacionCodigo, int limite) {
        List<ClimaActual> lista = new ArrayList<>();
        String sql = "SELECT hora_api, temperatura, precipitacion FROM consulta_clima "
                + "WHERE estacion_codigo = ? ORDER BY id DESC LIMIT ?";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estacionCodigo);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ClimaActual(rs.getDouble("temperatura"), rs.getDouble("precipitacion"),
                            rs.getString("hora_api")));
                }
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Consultar historial de clima");
        }
        return lista;
    }
}
