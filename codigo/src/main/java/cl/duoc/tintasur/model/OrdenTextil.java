package cl.duoc.tintasur.model;

import cl.duoc.tintasur.exception.ValidacionException;
import java.time.LocalDate;

public class OrdenTextil extends Orden {

    private static final int PRECIO_POR_COLOR = 800;
    private static final int COSTO_MATRICERIA = 15000;

    private String prenda;
    private int colores;

    public OrdenTextil(String codigo, LocalDate fechaIngreso, String descripcion, int cantidad,
                       Cliente cliente, String prenda, int colores) throws ValidacionException {
        super(codigo, fechaIngreso, descripcion, cantidad, cliente);
        setPrenda(prenda);
        setColores(colores);
    }

    @Override
    public String getPrefijo() {
        return "TX-";
    }

    @Override
    public String getTipo() {
        return "Textil";
    }

    @Override
    public int calcularPrecio() {
        return (precioPrenda() + PRECIO_POR_COLOR * colores) * getCantidad() + COSTO_MATRICERIA;
    }

    private int precioPrenda() {
        switch (prenda) {
            case "Polera":
                return 4500;
            case "Polerón":
                return 9000;
            default: // Gorro
                return 3500;
        }
    }

    @Override
    public String generarDetalleCotizacion() {
        return String.format("Textil: %s con estampado de %d color(es), %d unidad(es).",
                prenda, colores, getCantidad());
    }

    public String getPrenda() {
        return prenda;
    }

    public void setPrenda(String prenda) throws ValidacionException {
        this.prenda = Validaciones.enLista(prenda, Opciones.PRENDAS, "Prenda");
    }

    public int getColores() {
        return colores;
    }

    public void setColores(int colores) throws ValidacionException {
        this.colores = Validaciones.numeroEnRango(colores, 1, 6, "Colores de estampado");
    }
}
