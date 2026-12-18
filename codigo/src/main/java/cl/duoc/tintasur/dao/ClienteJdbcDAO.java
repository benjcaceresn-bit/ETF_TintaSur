package cl.duoc.tintasur.dao;

import cl.duoc.tintasur.conexion.ConexionBD;
import cl.duoc.tintasur.exception.ValidacionException;
import cl.duoc.tintasur.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteJdbcDAO implements ClienteDAO {

    private static final String SQL_LEER =
            "SELECT rut, nombre, telefono, correo FROM cliente ORDER BY nombre";

    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getString("rut"), rs.getString("nombre"),
                        rs.getString("telefono"), rs.getString("correo")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los clientes.", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un cliente con datos invalidos en la base: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No fue posible registrar al cliente " + cliente.getNombre() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar al cliente " + cliente.getNombre() + ".", e);
        }
    }
}
