package cl.duoc.tintasur.model;

import cl.duoc.tintasur.exception.ValidacionException;
import java.time.LocalDate;

public class OrdenGranFormato extends Orden {

    private double anchoCm;
    private double altoCm;
    private String material;

    public OrdenGranFormato(String codigo, LocalDate fechaIngreso, String descripcion, int cantidad,
                            Cliente cliente, double anchoCm, double altoCm, String material)
            throws ValidacionException {
        super(codigo, fechaIngreso, descripcion, cantidad, cliente);
        setAnchoCm(anchoCm);
        setAltoCm(altoCm);
        setMaterial(material);
    }

    @Override
    public String getPrefijo() {
        return "GF-";
    }

    @Override
    public String getTipo() {
        return "Gran formato";
    }

    @Override
    public int calcularPrecio() {
        double areaM2 = (anchoCm * altoCm) / 10000.0; // el area casi siempre tiene decimales
        return (int) Math.round(areaM2 * precioPorM2() * getCantidad());
    }

    private int precioPorM2() {
        switch (material) {
            case "Lona":
                return 8000;
            case "Vinilo":
                return 12000;
            default: // Tela banner
                return 10000;
        }
    }

    @Override
    public String generarDetalleCotizacion() {
        return String.format("Gran formato: %s x %s cm en %s, %d unidad(es).",
                formatearMedida(anchoCm), formatearMedida(altoCm), material, getCantidad());
    }

    private String formatearMedida(double medida) {
        if (medida == Math.rint(medida)) {
            return String.valueOf((long) medida);
        }
        return String.valueOf(medida).replace('.', ',');
    }

    public double getAnchoCm() {
        return anchoCm;
    }

    public void setAnchoCm(double anchoCm) throws ValidacionException {
        this.anchoCm = Validaciones.numeroEnRango(anchoCm, 50.0, 500.0, "Ancho (cm)");
    }

    public double getAltoCm() {
        return altoCm;
    }

    public void setAltoCm(double altoCm) throws ValidacionException {
        this.altoCm = Validaciones.numeroEnRango(altoCm, 50.0, 300.0, "Alto (cm)");
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ValidacionException {
        this.material = Validaciones.enLista(material, Opciones.MATERIALES, "Material");
    }
}
