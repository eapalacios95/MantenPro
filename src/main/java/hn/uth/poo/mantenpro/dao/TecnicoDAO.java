package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla tecnico. */
public class TecnicoDAO implements Repositorio<Tecnico, String> {

    @Override
    public void insertar(Tecnico t) {
        String sql = "INSERT INTO tecnico (codigo, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getCodigo());
            ps.setString(2, t.getNombre());
            ps.setString(3, t.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Guardar técnico");
        }
    }

    @Override
    public void actualizar(Tecnico t) {
        String sql = "UPDATE tecnico SET nombre = ?, telefono = ? WHERE codigo = ?";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getTelefono());
            ps.setString(3, t.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Actualizar técnico");
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM tecnico WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Eliminar técnico");
        }
    }

    @Override
    public Optional<Tecnico> buscarPorId(String codigo) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM tecnico WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Buscar técnico");
        }
    }

    @Override
    public List<Tecnico> listar() {
        List<Tecnico> lista = new ArrayList<>();
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM tecnico ORDER BY codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Listar técnicos");
        }
        return lista;
    }

    private Tecnico mapear(ResultSet rs) throws SQLException {
        return new Tecnico(rs.getString("codigo"), rs.getString("nombre"), rs.getString("telefono"));
    }
}
