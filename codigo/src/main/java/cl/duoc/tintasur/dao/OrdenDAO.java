package cl.duoc.tintasur.dao;

import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Orden;
import java.util.List;

public interface OrdenDAO {

    List<Orden> obtenerTodas(List<Cliente> clientes) throws PersistenciaException;

    void insertar(Orden orden) throws PersistenciaException;

    void actualizar(Orden orden) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
