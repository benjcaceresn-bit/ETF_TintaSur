package cl.duoc.tintasur.dao;

import cl.duoc.tintasur.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}
