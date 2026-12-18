package cl.duoc.tintasur;

import cl.duoc.tintasur.exception.ValidacionException;
import cl.duoc.tintasur.model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PruebaConsola {

    public static void main(String[] args) {
        try {
            Cliente cliente = new Cliente("12345678-9", "Panadería Los Andes", "912345678", "contacto@losandes.cl");

            List<Orden> ordenes = new ArrayList<>();
            ordenes.add(new OrdenGranFormato("GF-0123", LocalDate.now(), "Lona de fachada", 1,
                    cliente, 300, 100, "Lona"));
            ordenes.add(new OrdenPapeleria("PA-0001", LocalDate.now(), "Volantes de oferta", 500,
                    cliente, "A5", "Couché", true));
            ordenes.add(new OrdenGranFormato("GF-0124", LocalDate.now(), "Lona chica", 1,
                    cliente, 123, 77, "Lona"));
            ordenes.add(new OrdenTextil("TX-0457", LocalDate.now(), "Poleras del equipo", 20,
                    cliente, "Polera", 2));

            for (Orden o : ordenes) {
                cliente.agregarOrden(o);
                System.out.printf("%s | %s%n   Precio: $%,d%n", o, o.generarDetalleCotizacion(), o.calcularPrecio());
            }
            System.out.printf("Con 10%% de descuento (sobrecarga): $%,d%n", ordenes.get(0).calcularPrecio(10));

            ordenes.get(0).avanzarEstado();
            System.out.println("Estado tras avanzar: " + ordenes.get(0).getEstado());
        } catch (ValidacionException e) {
            System.out.println("Error de validacion: " + e.getMessage());
        }

        Cliente c = null;
        try {
            c = new Cliente("12345678-9", "Cliente Prueba", "912345678", "prueba@mail.cl");
            new OrdenTextil("GF-0001", LocalDate.now(), "Prefijo incorrecto", 1, c, "Gorro", 1);
        } catch (ValidacionException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
        try {
            new OrdenTextil("TX-0002", LocalDate.now(), "Colores de mas", 1, c, "Gorro", 9);
        } catch (ValidacionException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
        try {
            new OrdenGranFormato("GF-0003", LocalDate.now(), "Material invalido", 1, c, 100, 100, "Cartón");
        } catch (ValidacionException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
        try {
            new Cliente("12345678-9", "Cliente", "12345", "a@b.cl");
        } catch (ValidacionException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }
    }
}
