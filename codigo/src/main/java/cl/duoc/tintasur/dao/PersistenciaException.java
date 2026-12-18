package cl.duoc.tintasur.dao;

public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public String getDetalle() {
        if (getCause() != null && getCause().getMessage() != null) {
            return getMessage() + " (" + getCause().getMessage() + ")";
        }
        return getMessage();
    }
}
