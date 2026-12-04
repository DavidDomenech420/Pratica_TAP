package com.acme.salas.tests;

public class MiniTest {

    static int pasados = 0;
    static int fallados = 0;

    public static void check(String nombre, boolean condicion) {
        if (condicion) {
            pasados++;
            System.out.println("  [OK]    " + nombre);
        } else {
            fallados++;
            System.out.println("  [FALLO] " + nombre);
        }
    }

    public static void checkEquals(String nombre, Object esperado, Object real) {
        boolean igual = (esperado == null && real == null) || (esperado != null && esperado.equals(real));
        if (igual) {
            pasados++;
            System.out.println("  [OK]    " + nombre);
        } else {
            fallados++;
            System.out.println("  [FALLO] " + nombre + " -> esperado: " + esperado + ", real: " + real);
        }
    }

    public static int resumen() {
        System.out.println();
        System.out.println("Resultado: " + pasados + " OK, " + fallados + " fallos");
        return fallados == 0 ? 0 : 1;
    }
}
