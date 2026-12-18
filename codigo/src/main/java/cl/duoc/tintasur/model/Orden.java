package cl.duoc.tintasur.model;

import cl.duoc.tintasur.exception.ValidacionException;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Clase abstracta base (C1). Reune los datos comunes de toda orden y obliga
 * a cada tipo a definir su propio calculo de precio (C2, polimorfismo).
 */
public abstract class Orden implements Cotizable {

    private final String codigo; // no tiene setter: no se puede modificar una vez registrado (C5)
    private final LocalDate fechaIngreso;
    private String descripcion;
    private int cantidad;
    private String estado;
    private Cliente cliente;

    protected Orden(String codigo, LocalDate fechaIngreso, String descripcion, int cantidad, Cliente cliente)
            throws ValidacionException {
        this.codigo = Validaciones.conFormato(codigo, "[A-Z]{2}-\\d{4}", "Código", getPrefijo() + "0123");
        if (!this.codigo.startsWith(getPrefijo())) {
            throw new ValidacionException("El código de una orden de tipo " + getTipo()
                    + " debe comenzar con '" + getPrefijo() + "'. Ejemplo: " + getPrefijo() + "0123.");
        }
        if (fechaIngreso == null) {
            throw new ValidacionException("La fecha de ingreso es obligatoria.");
        }
        if (fechaIngreso.isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de ingreso no puede ser posterior a hoy.");
        }
        if (cliente == null) {
            throw new ValidacionException("La orden debe estar asociada a un cliente.");
        }
        this.fechaIngreso = fechaIngreso;
        setDescripcion(descripcion);
        setCantidad(cantidad);
        this.cliente = cliente;
        this.estado = Opciones.ESTADOS.get(0); // toda orden se registra en el primer estado (C6)
    }

    // ----- Metodos abstractos: cada tipo los redefine (polimorfismo) -----

    /**
     * Precio de la orden en pesos, como numero entero (C2). Cada tipo aplica su propia regla
     * y redondea una sola vez al final, al peso mas cercano (0,5 sube).
     */
    public abstract int calcularPrecio();

    /** Prefijo del codigo, por ejemplo "GF-". */
    public abstract String getPrefijo();

    /** Nombre legible del tipo, por ejemplo "Gran formato". */
    public abstract String getTipo();

    // ----- Sobrecarga (IL 1.2): mismo nombre, distinta firma -----

    /** Precio con un porcentaje de descuento aplicado (util para la regla R4). */
    public int calcularPrecio(double porcentajeDescuento) {
        return (int) Math.round(calcularPrecio() * (1 - porcentajeDescuento / 100.0));
    }

    // ----- Comportamiento comun -----

    /** Avanza al estado siguiente; falla si ya esta en el ultimo. */
    public void avanzarEstado() throws ValidacionException {
        int posicion = Opciones.ESTADOS.indexOf(estado);
        if (posicion == Opciones.ESTADOS.size() - 1) {
            throw new ValidacionException("La orden ya esta en el ultimo estado (" + estado + ").");
        }
        this.estado = Opciones.ESTADOS.get(posicion + 1);
    }

    /** Indica si la orden esta en el ultimo estado de la lista. */
    public boolean estaEnUltimoEstado() {
        return Opciones.ESTADOS.indexOf(estado) == Opciones.ESTADOS.size() - 1;
    }

    // ----- Getters y setters (el codigo y la fecha no tienen setter) -----

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionException {
        this.descripcion = Validaciones.textoObligatorio(descripcion, "Descripción");
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws ValidacionException {
        this.cantidad = Validaciones.numeroEnRango(cantidad, 1, 1000, "Cantidad");
    }

    public String getEstado() {
        return estado;
    }

    /** Uso interno de la capa de persistencia al reconstruir una orden desde la BD. */
    public void setEstado(String estado) throws ValidacionException {
        this.estado = Validaciones.enLista(estado, Opciones.ESTADOS, "Estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /** Precio formateado para mostrar en la tabla, por ejemplo "$24.000". */
    public String getPrecioTexto() {
        return String.format(Locale.of("es", "CL"), "$%,d", calcularPrecio());
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " - " + estado;
    }
}
