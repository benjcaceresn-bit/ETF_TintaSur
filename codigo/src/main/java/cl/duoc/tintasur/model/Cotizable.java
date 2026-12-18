package cl.duoc.tintasur.model;

/** Contrato comun (C3): todo lo que se puede cotizar genera su propio detalle. */
public interface Cotizable {

    String generarDetalleCotizacion();
}
