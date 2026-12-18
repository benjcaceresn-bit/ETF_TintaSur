package cl.duoc.tintasur.dao;

import cl.duoc.tintasur.conexion.ConexionBD;
import cl.duoc.tintasur.exception.ValidacionException;
import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Orden;
import cl.duoc.tintasur.model.OrdenGranFormato;
import cl.duoc.tintasur.model.OrdenPapeleria;
import cl.duoc.tintasur.model.OrdenTextil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdenJdbcDAO implements OrdenDAO {

    private static final String GRAN_FORMATO = "Gran formato";
    private static final String PAPELERIA = "Papelería";
    private static final String TEXTIL = "Textil";

    private static final String SQL_LEER =
            "SELECT o.codigo, t.descripcion AS tipo, e.descripcion AS estado, o.rut_cliente, "
            + "o.fecha_ingreso, o.descripcion, o.cantidad, "
            + "g.ancho_cm, g.alto_cm, g.material, "
            + "p.formato, p.papel, p.doble_cara, "
            + "x.prenda, x.colores "
            + "FROM orden o "
            + "JOIN tipo_orden t ON t.id_tipo = o.id_tipo "
            + "JOIN estado_orden e ON e.id_estado = o.id_estado "
            + "LEFT JOIN orden_gran_formato g ON g.orden_codigo = o.codigo "
            + "LEFT JOIN orden_papeleria p ON p.orden_codigo = o.codigo "
            + "LEFT JOIN orden_textil x ON x.orden_codigo = o.codigo "
            + "ORDER BY o.fecha_ingreso, o.codigo";

    private static final String SQL_INSERTAR_BASE =
            "INSERT INTO orden (codigo, id_tipo, id_estado, rut_cliente, fecha_ingreso, descripcion, cantidad) "
            + "VALUES (?, (SELECT id_tipo FROM tipo_orden WHERE descripcion = ?), "
            + "(SELECT id_estado FROM estado_orden WHERE descripcion = ?), ?, ?, ?, ?)";

    private static final String SQL_INSERTAR_GRAN_FORMATO =
            "INSERT INTO orden_gran_formato (orden_codigo, ancho_cm, alto_cm, material) VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERTAR_PAPELERIA =
            "INSERT INTO orden_papeleria (orden_codigo, formato, papel, doble_cara) VALUES (?, ?, ?, ?)";

    private static final String SQL_INSERTAR_TEXTIL =
            "INSERT INTO orden_textil (orden_codigo, prenda, colores) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_BASE =
            "UPDATE orden SET id_estado = (SELECT id_estado FROM estado_orden WHERE descripcion = ?), "
            + "fecha_ingreso = ?, descripcion = ?, cantidad = ? WHERE codigo = ?";

    private static final String SQL_ACTUALIZAR_GRAN_FORMATO =
            "UPDATE orden_gran_formato SET ancho_cm = ?, alto_cm = ?, material = ? WHERE orden_codigo = ?";

    private static final String SQL_ACTUALIZAR_PAPELERIA =
            "UPDATE orden_papeleria SET formato = ?, papel = ?, doble_cara = ? WHERE orden_codigo = ?";

    private static final String SQL_ACTUALIZAR_TEXTIL =
            "UPDATE orden_textil SET prenda = ?, colores = ? WHERE orden_codigo = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM orden WHERE codigo = ?";

    @Override
    public List<Orden> obtenerTodas(List<Cliente> clientes) throws PersistenciaException {
        Map<String, Cliente> porRut = new HashMap<>();
        for (Cliente c : clientes) {
            porRut.put(c.getRut(), c);
        }
        List<Orden> ordenes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(mapear(rs, porRut));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las órdenes.", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay una orden con datos inválidos en la base: " + e.getMessage(), e);
        }
        return ordenes;
    }

    @Override
    public void insertar(Orden orden) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                insertarBase(con, orden);
                insertarDetalle(con, orden);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la orden " + orden.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(Orden orden) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                actualizarBase(con, orden);
                actualizarDetalle(con, orden);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la orden " + orden.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String error = "No fue posible eliminar la orden " + codigo + ".";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    private void insertarBase(Connection con, Orden orden) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_BASE)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getTipo());
            ps.setString(3, orden.getEstado());
            ps.setString(4, orden.getCliente().getRut());
            ps.setDate(5, Date.valueOf(orden.getFechaIngreso()));
            ps.setString(6, orden.getDescripcion());
            ps.setInt(7, orden.getCantidad());
            verificarInsercion(ps.executeUpdate(), orden.getCodigo());
        }
    }

    private void insertarDetalle(Connection con, Orden orden) throws SQLException {
        if (orden instanceof OrdenGranFormato gf) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_GRAN_FORMATO)) {
                ps.setString(1, orden.getCodigo());
                ps.setDouble(2, gf.getAnchoCm());
                ps.setDouble(3, gf.getAltoCm());
                ps.setString(4, gf.getMaterial());
                verificarInsercion(ps.executeUpdate(), orden.getCodigo());
            }
        } else if (orden instanceof OrdenPapeleria pa) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_PAPELERIA)) {
                ps.setString(1, orden.getCodigo());
                ps.setString(2, pa.getFormato());
                ps.setString(3, pa.getPapel());
                ps.setBoolean(4, pa.isDobleCara());
                verificarInsercion(ps.executeUpdate(), orden.getCodigo());
            }
        } else if (orden instanceof OrdenTextil tx) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_TEXTIL)) {
                ps.setString(1, orden.getCodigo());
                ps.setString(2, tx.getPrenda());
                ps.setInt(3, tx.getColores());
                verificarInsercion(ps.executeUpdate(), orden.getCodigo());
            }
        }
    }

    private void actualizarBase(Connection con, Orden orden) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_BASE)) {
            ps.setString(1, orden.getEstado());
            ps.setDate(2, Date.valueOf(orden.getFechaIngreso()));
            ps.setString(3, orden.getDescripcion());
            ps.setInt(4, orden.getCantidad());
            ps.setString(5, orden.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe la orden con codigo " + orden.getCodigo());
            }
        }
    }

    private void actualizarDetalle(Connection con, Orden orden) throws SQLException {
        if (orden instanceof OrdenGranFormato gf) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_GRAN_FORMATO)) {
                ps.setDouble(1, gf.getAnchoCm());
                ps.setDouble(2, gf.getAltoCm());
                ps.setString(3, gf.getMaterial());
                ps.setString(4, orden.getCodigo());
                verificarActualizacion(ps.executeUpdate(), orden.getCodigo());
            }
        } else if (orden instanceof OrdenPapeleria pa) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_PAPELERIA)) {
                ps.setString(1, pa.getFormato());
                ps.setString(2, pa.getPapel());
                ps.setBoolean(3, pa.isDobleCara());
                ps.setString(4, orden.getCodigo());
                verificarActualizacion(ps.executeUpdate(), orden.getCodigo());
            }
        } else if (orden instanceof OrdenTextil tx) {
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_TEXTIL)) {
                ps.setString(1, tx.getPrenda());
                ps.setInt(2, tx.getColores());
                ps.setString(3, orden.getCodigo());
                verificarActualizacion(ps.executeUpdate(), orden.getCodigo());
            }
        }
    }

    private void verificarInsercion(int filas, String codigo) throws SQLException {
        if (filas != 1) {
            throw new SQLException("La insercion de la orden " + codigo + " afecto " + filas + " filas.");
        }
    }

    private void verificarActualizacion(int filas, String codigo) throws SQLException {
        if (filas == 0) {
            throw new SQLException("No se encontro el registro que se debia actualizar de la orden " + codigo + ".");
        }
    }

    private Orden mapear(ResultSet rs, Map<String, Cliente> clientes) throws SQLException, ValidacionException {
        String codigo = rs.getString("codigo");
        Cliente cliente = clientes.get(rs.getString("rut_cliente"));
        if (cliente == null) {
            throw new ValidacionException("La orden " + codigo + " apunta a un cliente que no existe.");
        }
        java.time.LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad");

        Orden orden;
        switch (rs.getString("tipo")) {
            case GRAN_FORMATO:
                orden = new OrdenGranFormato(codigo, fecha, descripcion, cantidad, cliente,
                        rs.getDouble("ancho_cm"), rs.getDouble("alto_cm"), rs.getString("material"));
                break;
            case PAPELERIA:
                orden = new OrdenPapeleria(codigo, fecha, descripcion, cantidad, cliente,
                        rs.getString("formato"), rs.getString("papel"), rs.getBoolean("doble_cara"));
                break;
            case TEXTIL:
                orden = new OrdenTextil(codigo, fecha, descripcion, cantidad, cliente,
                        rs.getString("prenda"), rs.getInt("colores"));
                break;
            default:
                throw new ValidacionException("La orden " + codigo + " tiene un tipo desconocido.");
        }
        orden.setEstado(rs.getString("estado"));
        return orden;
    }
}
