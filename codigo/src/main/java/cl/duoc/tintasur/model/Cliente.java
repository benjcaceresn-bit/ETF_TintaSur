package cl.duoc.tintasur.model;

import cl.duoc.tintasur.exception.ValidacionException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Entidad relacionada (C4): un cliente puede tener varias ordenes. */
public class Cliente {

    private final String rut;
    private String nombre;
    private String telefono;
    private String correo;
    // Colaboracion entre objetos: relacion de uno a muchos (IL 1.3) con coleccion tipada (IL 1.6)
    private final List<Orden> ordenes = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono, String correo) throws ValidacionException {
        this.rut = Validaciones.conFormato(rut, "\\d{7,8}-[\\dkK]", "RUT", "12345678-9");
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validaciones.textoObligatorio(nombre, "Nombre o razón social");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validaciones.conFormato(telefono, "\\d{9}", "Teléfono", "912345678");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        this.correo = Validaciones.conFormato(correo, "[^@\\s]+@[^@\\s]+\\.[^@\\s]+", "Correo", "contacto@empresa.cl");
    }

    /** Vista de solo lectura: la lista interna no se puede modificar desde afuera. */
    public List<Orden> getOrdenes() {
        return Collections.unmodifiableList(ordenes);
    }

    public void agregarOrden(Orden orden) {
        ordenes.add(orden);
    }

    public boolean quitarOrden(Orden orden) {
        return ordenes.remove(orden);
    }

    public int cantidadOrdenes() {
        return ordenes.size();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
