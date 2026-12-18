package cl.duoc.tintasur.dao;

import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Orden;
import java.util.ArrayList;
import java.util.List;

public class OrdenMemoriaDAO implements OrdenDAO {

    private final List<Orden> ordenes = new ArrayList<>();

    @Override
    public List<Orden> obtenerTodas(List<Cliente> clientes) {
        return new ArrayList<>(ordenes);
    }

    @Override
    public void insertar(Orden orden) {
        ordenes.add(orden);
    }

    @Override
    public void actualizar(Orden orden) {
        for (int i = 0; i < ordenes.size(); i++) {
            if (ordenes.get(i).getCodigo().equals(orden.getCodigo())) {
                ordenes.set(i, orden);
                return;
            }
        }
    }

    @Override
    public void eliminar(String codigo) {
        ordenes.removeIf(o -> o.getCodigo().equals(codigo));
    }
}
