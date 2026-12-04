package com.acme.salas.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Utils {

    public static int toMinutes(String hora) {
        // espera HH:mm
        String[] partes = hora.split(":");
        int h = Integer.parseInt(partes[0]);
        int m = Integer.parseInt(partes[1]);
        return h * 60 + m;
    }

    public static boolean esHoraValida(String hora) {
        if (hora == null) return false;
        if (!hora.matches("\\d{2}:\\d{2}")) return false;
        try {
            int min = toMinutes(hora);
            return min >= 0 && min <= 1439;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean esFechaValida(String fecha) {
        if (fecha == null) return false;
        try {
            LocalDate.parse(fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String hoy() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public static String json(String valor) {
        if (valor == null) return "";
        return valor.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    public static String html(String valor) {
        if (valor == null) return "";
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static String limpiarCsv(String valor) {
        if (valor == null) return "";
        return valor.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }

    public static int parseIntSeguro(String valor, int porDefecto) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            return porDefecto;
        }
    }
}
