package cl.duoc.tintasur.model;

import cl.duoc.tintasur.exception.ValidacionException;
import java.time.LocalDate;

public class OrdenPapeleria extends Orden {

    private String formato;
    private String papel;
    private boolean dobleCara;

    public OrdenPapeleria(String codigo, LocalDate fechaIngreso, String descripcion, int cantidad,
                          Cliente cliente, String formato, String papel, boolean dobleCara)
            throws ValidacionException {
        super(codigo, fechaIngreso, descripcion, cantidad, cliente);
        setFormato(formato);
        setPapel(papel);
        this.dobleCara = dobleCara;
    }

    @Override
    public String getPrefijo() {
        return "PA-";
    }

    @Override
    public String getTipo() {
        return "Papelería";
    }

    @Override
    public int calcularPrecio() {
        double unitario = precioUnitario();
        if (dobleCara) {
            unitario *= 1.5;
        }
        double total = unitario * getCantidad();
        if (papel.equals("Couché")) {
            total *= 1.2;
        }
        return (int) Math.round(total);
    }

    private int precioUnitario() {
        switch (formato) {
            case "A5":
                return 60;
            case "A4":
                return 100;
            default: // A3
                return 180;
        }
    }

    @Override
    public String generarDetalleCotizacion() {
        return String.format("Papelería: formato %s en papel %s, %s, %d unidad(es).",
                formato, papel, dobleCara ? "doble cara" : "una cara", getCantidad());
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) throws ValidacionException {
        this.formato = Validaciones.enLista(formato, Opciones.FORMATOS, "Formato");
    }

    public String getPapel() {
        return papel;
    }

    public void setPapel(String papel) throws ValidacionException {
        this.papel = Validaciones.enLista(papel, Opciones.PAPELES, "Tipo de papel");
    }

    public boolean isDobleCara() {
        return dobleCara;
    }

    public void setDobleCara(boolean dobleCara) {
        this.dobleCara = dobleCara;
    }
}
