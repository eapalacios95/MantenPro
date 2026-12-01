package hn.uth.poo.mantenpro.dao;

import hn.uth.poo.mantenpro.conexion.ConexionSQLite;
import hn.uth.poo.mantenpro.excepciones.DatosException;
import hn.uth.poo.mantenpro.modelo.Equipo;
import hn.uth.poo.mantenpro.modelo.EstadoTicket;
import hn.uth.poo.mantenpro.modelo.Prioridad;
import hn.uth.poo.mantenpro.modelo.RegistroAtencion;
import hn.uth.poo.mantenpro.modelo.Tecnico;
import hn.uth.poo.mantenpro.modelo.Ticket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Acceso a las tablas ticket y registro_atencion.
 * Incluye las dos transacciones del sistema: crear ticket (actualiza el equipo)
 * y cerrar ticket (guarda la atención final y devuelve el equipo a operativo).
 */
public class TicketDAO implements Repositorio<Ticket, Integer> {

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final TecnicoDAO tecnicoDAO = new TecnicoDAO();

    /**
     * Inserta el ticket y, en la misma transacción, guarda el estado operativo del equipo
     * (si la prioridad es ALTA el servicio ya lo marcó fuera de servicio).
     */
    @Override
    public void insertar(Ticket t) {
        String sql = "INSERT INTO ticket (equipo_codigo, tecnico_codigo, descripcion, prioridad, estado, fecha) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionSQLite.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, t.getEquipo().getCodigo());
                ps.setString(2, t.getTecnico().getCodigo());
                ps.setString(3, t.getDescripcion());
                ps.setString(4, t.getPrioridad().name());
                ps.setString(5, t.getEstado().name());
                ps.setString(6, t.getFecha().format(Ticket.FORMATO_FECHA));
                ps.executeUpdate();
                int numero;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se generó el número del ticket.");
                    }
                    numero = keys.getInt(1);
                }
                EquipoDAO.actualizarOperativo(con, t.getEquipo().getCodigo(), t.getEquipo().isOperativo());
                con.commit();
                t.asignarNumero(numero);
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Crear ticket");
        }
    }

    /** Actualiza técnico, descripción, prioridad y estado. */
    @Override
    public void actualizar(Ticket t) {
        String sql = "UPDATE ticket SET tecnico_codigo = ?, descripcion = ?, prioridad = ?, estado = ? WHERE numero = ?";
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getTecnico().getCodigo());
            ps.setString(2, t.getDescripcion());
            ps.setString(3, t.getPrioridad().name());
            ps.setString(4, t.getEstado().name());
            ps.setInt(5, t.getNumero());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Actualizar ticket");
        }
    }

    @Override
    public void eliminar(Integer numero) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM ticket WHERE numero = ?")) {
            ps.setInt(1, numero);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Eliminar ticket");
        }
    }

    /** Guarda una atención parcial de un ticket EN_PROCESO. */
    public void agregarAtencion(Ticket t, RegistroAtencion r) {
        try (Connection con = ConexionSQLite.obtener()) {
            insertarAtencion(con, t.getNumero(), r);
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Registrar atención");
        }
    }

    /**
     * TRANSACCIÓN: guarda la atención final, cambia el ticket a CERRADO y devuelve el equipo
     * a operativo. Si algo falla se hace rollback y no queda nada a medias.
     */
    public void cerrarTicket(Ticket t, RegistroAtencion atencionFinal) {
        try (Connection con = ConexionSQLite.obtener()) {
            con.setAutoCommit(false);
            try {
                insertarAtencion(con, t.getNumero(), atencionFinal);
                try (PreparedStatement ps = con.prepareStatement("UPDATE ticket SET estado = ? WHERE numero = ?")) {
                    ps.setString(1, EstadoTicket.CERRADO.name());
                    ps.setInt(2, t.getNumero());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("El ticket " + t.getNumeroFormateado() + " no existe.");
                    }
                }
                EquipoDAO.actualizarOperativo(con, t.getEquipo().getCodigo(), true);
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Cerrar ticket");
        }
    }

    private void insertarAtencion(Connection con, int numero, RegistroAtencion r) throws SQLException {
        String sql = "INSERT INTO registro_atencion (ticket_numero, fecha, detalle, horas, repuestos) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numero);
            ps.setString(2, r.getFecha().toString());
            ps.setString(3, r.getDetalle());
            ps.setDouble(4, r.getHoras());
            ps.setString(5, r.getRepuestos());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Ticket> buscarPorId(Integer numero) {
        return cargar(numero).stream().findFirst();
    }

    @Override
    public List<Ticket> listar() {
        return cargar(null);
    }

    public int contarPorTecnicoYEstado(String tecnicoCodigo, EstadoTicket estado) {
        return contar("SELECT COUNT(*) FROM ticket WHERE tecnico_codigo = ? AND estado = ?", tecnicoCodigo, estado.name());
    }

    /** Tickets ABIERTO o EN_PROCESO de un equipo. */
    public int contarNoCerradosPorEquipo(String equipoCodigo) {
        return contar("SELECT COUNT(*) FROM ticket WHERE equipo_codigo = ? AND estado <> 'CERRADO'", equipoCodigo);
    }

    /** Tickets ABIERTO o EN_PROCESO de cualquier equipo de la estación. */
    public int contarNoCerradosPorEstacion(String estacionCodigo) {
        return contar("SELECT COUNT(*) FROM ticket t JOIN equipo e ON e.codigo = t.equipo_codigo "
                + "WHERE e.estacion_codigo = ? AND t.estado <> 'CERRADO'", estacionCodigo);
    }

    public int contarAltaNoCerradosPorEquipo(String equipoCodigo) {
        return contar("SELECT COUNT(*) FROM ticket WHERE equipo_codigo = ? AND prioridad = 'ALTA' AND estado <> 'CERRADO'",
                equipoCodigo);
    }

    public int contarPorEquipo(String equipoCodigo) {
        return contar("SELECT COUNT(*) FROM ticket WHERE equipo_codigo = ?", equipoCodigo);
    }

    public int contarPorTecnico(String tecnicoCodigo) {
        return contar("SELECT COUNT(*) FROM ticket WHERE tecnico_codigo = ?", tecnicoCodigo);
    }

    private int contar(String sql, String... parametros) {
        try (Connection con = ConexionSQLite.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Consultar tickets");
        }
    }

    /** Carga un ticket (numero != null) o todos, resolviendo equipos y técnicos con Map. */
    private List<Ticket> cargar(Integer numero) {
        Map<String, Equipo> equipos = equipoDAO.listar().stream()
                .collect(Collectors.toMap(Equipo::getCodigo, Function.identity()));
        Map<String, Tecnico> tecnicos = tecnicoDAO.listar().stream()
                .collect(Collectors.toMap(Tecnico::getCodigo, Function.identity()));
        Map<Integer, List<RegistroAtencion>> atenciones = new HashMap<>();
        List<Ticket> tickets = new ArrayList<>();

        String filtro = numero != null ? " WHERE numero = ?" : "";
        String filtroAt = numero != null ? " WHERE ticket_numero = ?" : "";
        try (Connection con = ConexionSQLite.obtener()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM registro_atencion" + filtroAt + " ORDER BY id")) {
                if (numero != null) ps.setInt(1, numero);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        RegistroAtencion r = new RegistroAtencion(LocalDate.parse(rs.getString("fecha")),
                                rs.getString("detalle"), rs.getDouble("horas"), rs.getString("repuestos"));
                        atenciones.computeIfAbsent(rs.getInt("ticket_numero"), k -> new ArrayList<>()).add(r);
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement("SELECT * FROM ticket" + filtro + " ORDER BY numero DESC")) {
                if (numero != null) ps.setInt(1, numero);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int num = rs.getInt("numero");
                        Equipo equipo = equipos.get(rs.getString("equipo_codigo"));
                        Tecnico tecnico = tecnicos.get(rs.getString("tecnico_codigo"));
                        if (equipo == null || tecnico == null) {
                            throw new DatosException("El ticket " + num + " referencia un equipo o técnico inexistente.");
                        }
                        tickets.add(Ticket.desdeBaseDatos(num, equipo, tecnico, rs.getString("descripcion"),
                                Prioridad.valueOf(rs.getString("prioridad")),
                                EstadoTicket.valueOf(rs.getString("estado")),
                                LocalDateTime.parse(rs.getString("fecha"), Ticket.FORMATO_FECHA),
                                atenciones.getOrDefault(num, new ArrayList<>())));
                    }
                }
            }
        } catch (SQLException ex) {
            throw ErroresBD.traducir(ex, "Cargar tickets");
        }
        return tickets;
    }
}
