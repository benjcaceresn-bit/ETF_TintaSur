package cl.duoc.tintasur.repository;

import cl.duoc.tintasur.dao.ClienteDAO;
import cl.duoc.tintasur.dao.OrdenDAO;
import cl.duoc.tintasur.dao.PersistenciaException;
import cl.duoc.tintasur.exception.ValidacionException;
import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Orden;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class OrdenRepository {

    private final OrdenDAO ordenDao;
    private final ClienteDAO clienteDao;
    private final ObservableList<Orden> ordenes = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    public OrdenRepository(OrdenDAO ordenDao, ClienteDAO clienteDao) {
        this.ordenDao = ordenDao;
        this.clienteDao = clienteDao;
    }

    public ObservableList<Orden> getOrdenes() {
        return ordenes;
    }

    public ObservableList<Cliente> getClientes() {
        return clientes;
    }

    public void cargarDatos() throws PersistenciaException {
        List<Cliente> leidos = clienteDao.obtenerTodos();
        List<Orden> ordenesLeidas = ordenDao.obtenerTodas(leidos);
        for (Orden orden : ordenesLeidas) {
            orden.getCliente().agregarOrden(orden);
        }
        clientes.setAll(leidos);
        ordenes.setAll(ordenesLeidas);
    }

    public boolean existeCodigo(String codigo) {
        for (Orden o : ordenes) {
            if (o.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    public boolean existeCliente(String rut) {
        for (Cliente c : clientes) {
            if (c.getRut().equals(rut)) {
                return true;
            }
        }
        return false;
    }

    public void agregarCliente(Cliente cliente) throws ValidacionException, PersistenciaException {
        if (existeCliente(cliente.getRut())) {
            throw new ValidacionException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        clienteDao.insertar(cliente);
        clientes.add(cliente);
    }

    public void agregarOrden(Orden orden) throws ValidacionException, PersistenciaException {
        if (existeCodigo(orden.getCodigo())) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        ordenDao.insertar(orden);
        ordenes.add(orden);
        orden.getCliente().agregarOrden(orden);
    }

    public void registrarOrden(Orden orden, boolean clienteNuevo) throws ValidacionException, PersistenciaException {
        if (existeCodigo(orden.getCodigo())) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        if (clienteNuevo) {
            agregarCliente(orden.getCliente());
        }
        agregarOrden(orden);
    }

    public void reemplazarOrden(Orden vieja, Orden nueva) throws ValidacionException, PersistenciaException {
        ordenDao.actualizar(nueva);
        int posicion = ordenes.indexOf(vieja);
        ordenes.set(posicion, nueva);
        vieja.getCliente().quitarOrden(vieja);
        nueva.getCliente().agregarOrden(nueva);
    }

    public void eliminarOrden(Orden orden) throws ValidacionException, PersistenciaException {
        ordenDao.eliminar(orden.getCodigo());
        ordenes.remove(orden);
        orden.getCliente().quitarOrden(orden);
    }
}
