package cl.duoc.tintasur.dao;

public class FabricaDAO {

    private FabricaDAO() {
    }

    public static OrdenDAO crearOrdenDAO() {
        return new OrdenMemoriaDAO();
    }

    public static ClienteDAO crearClienteDAO() {
        return new ClienteMemoriaDAO();
    }
}
