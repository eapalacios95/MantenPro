package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.integracion.RespuestaPublicacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;

/** Bitácora en SQLite de los informes enviados al servicio REST. */
public class PublicacionDAO {

    public void registrar(int ticketNumero, RespuestaPublicacion r) {
        String sql = "INSERT INTO publicacion_informe (ticket_numero, metodo, codigo_http, id_remoto, fecha) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ticketNumero);
            ps.setString(2, r.getMetodo());
            ps.setInt(3, r.getCodigoHttp());
            if (r.getIdRemoto() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, r.getIdRemoto());
            }
            ps.setString(5, LocalDateTime.now().withNano(0).toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "Registrar publicación");
        }
    }
}
