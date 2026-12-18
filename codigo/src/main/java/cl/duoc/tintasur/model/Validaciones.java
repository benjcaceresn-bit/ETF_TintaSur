package cl.duoc.tintasur.model;

import cl.duoc.tintasur.exception.ValidacionException;
import java.util.List;

public final class Validaciones {

    private Validaciones() {
    }

    public static String textoObligatorio(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    public static int numeroEnRango(int valor, int min, int max, String campo) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static double numeroEnRango(double valor, double min, double max, String campo) throws ValidacionException {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static String conFormato(String valor, String regex, String campo, String ejemplo) throws ValidacionException {
        String limpio = textoObligatorio(valor, campo);
        if (!limpio.matches(regex)) {
            throw new ValidacionException("El campo '" + campo + "' no tiene un formato valido. Ejemplo: " + ejemplo + ".");
        }
        return limpio;
    }

    public static String enLista(String valor, List<String> opciones, String campo) throws ValidacionException {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException("El campo '" + campo + "' debe ser una de estas opciones: "
                    + String.join(", ", opciones) + ".");
        }
        return valor;
    }
}
