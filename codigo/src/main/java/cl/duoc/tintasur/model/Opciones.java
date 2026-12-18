package cl.duoc.tintasur.model;

import java.util.List;

public final class Opciones {

    public static final List<String> TIPOS = List.of("Gran formato", "Papelería", "Textil");
    public static final List<String> ESTADOS = List.of("Cotizada", "En producción", "Lista", "Retirada");
    public static final List<String> MATERIALES = List.of("Lona", "Vinilo", "Tela banner");
    public static final List<String> FORMATOS = List.of("A5", "A4", "A3");
    public static final List<String> PAPELES = List.of("Bond", "Couché", "Kraft");
    public static final List<String> PRENDAS = List.of("Polera", "Polerón", "Gorro");

    private Opciones() {
    }
}
