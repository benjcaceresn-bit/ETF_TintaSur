package cl.duoc.tintasur.dao;

import cl.duoc.tintasur.model.Cliente;
import java.util.ArrayList;
import java.util.List;

public class ClienteMemoriaDAO implements ClienteDAO {

    private final List<Cliente> clientes = new ArrayList<>();

    @Override
    public List<Cliente> obtenerTodos() {
        return new ArrayList<>(clientes);
    }

    @Override
    public void insertar(Cliente cliente) {
        clientes.add(cliente);
    }
}
