package cl.duoc.tintasur.dao;

public class FabricaDAO {

    private static final String ALMACENAMIENTO = "mysql";

    private FabricaDAO() {
    }

    public static OrdenDAO crearOrdenDAO() {
        if (ALMACENAMIENTO.equals("mysql")) {
            return new OrdenJdbcDAO();
        }
        return new OrdenMemoriaDAO();
    }

    public static ClienteDAO crearClienteDAO() {
        if (ALMACENAMIENTO.equals("mysql")) {
            return new ClienteJdbcDAO();
        }
        return new ClienteMemoriaDAO();
    }
}
