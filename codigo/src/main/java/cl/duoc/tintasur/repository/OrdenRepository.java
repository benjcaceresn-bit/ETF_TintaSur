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

/**
 * Centraliza las operaciones sobre las ordenes y los clientes para el controlador.
 * Primero hace la operacion en el DAO (almacenamiento) y, solo si resulto bien, actualiza las listas
 * observables que muestra la tabla. Trabaja unicamente con las interfaces DAO: no sabe si los datos
 * se guardan en memoria o en una base de datos.
 */
public class OrdenRepository {

    private final OrdenDAO ordenDao;
    private final ClienteDAO clienteDao;
    private final ObservableList<Orden> ordenes = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    /** Los DAO llegan por el constructor (inyeccion de dependencias). */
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

    /** Lee clientes y ordenes desde el almacenamiento y las deja listas para mostrar. */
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

    /**
     * Registra una orden nueva. Primero revisa que el codigo no este repetido, para no dejar
     * registrado un cliente nuevo si la orden despues es rechazada.
     */
    public void registrarOrden(Orden orden, boolean clienteNuevo) throws ValidacionException, PersistenciaException {
        if (existeCodigo(orden.getCodigo())) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        if (clienteNuevo) {
            agregarCliente(orden.getCliente());
        }
        agregarOrden(orden);
    }

    /** Reemplaza una orden por su version editada (mismo codigo); la tabla se actualiza sola. */
    public void reemplazarOrden(Orden vieja, Orden nueva) throws ValidacionException, PersistenciaException {
        validarModificable(vieja, "editar");
        ordenDao.actualizar(nueva);
        int posicion = ordenes.indexOf(vieja);
        ordenes.set(posicion, nueva);
        vieja.getCliente().quitarOrden(vieja);
        nueva.getCliente().agregarOrden(nueva);
    }

    public void eliminarOrden(Orden orden) throws ValidacionException, PersistenciaException {
        validarModificable(orden, "eliminar");
        ordenDao.eliminar(orden.getCodigo());
        ordenes.remove(orden);
        orden.getCliente().quitarOrden(orden);
    }

    /** R1: la orden pasa al estado siguiente; falla si ya esta en el ultimo o si no se pudo guardar. */
    public void avanzarEstado(Orden orden) throws ValidacionException, PersistenciaException {
        String anterior = orden.getEstado();
        orden.avanzarEstado();
        try {
            ordenDao.actualizar(orden);
        } catch (PersistenciaException e) {
            orden.setEstado(anterior); // si no se pudo guardar, la orden vuelve a su estado anterior
            throw e;
        }
        int posicion = ordenes.indexOf(orden);
        ordenes.set(posicion, orden); // avisa a la tabla que la fila cambio
    }

    /** R1: una orden en el ultimo estado (Retirada) no se puede editar ni eliminar. */
    private void validarModificable(Orden orden, String accion) throws ValidacionException {
        if (orden.estaEnUltimoEstado()) {
            throw new ValidacionException("Una orden en estado " + orden.getEstado() + " no se puede " + accion + ".");
        }
    }
}
