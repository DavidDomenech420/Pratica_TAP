package com.acme.salas.tests;

import com.acme.salas.util.Utils;

public class UtilsTest {

    public static void run() {
        System.out.println("UtilsTest");
        MiniTest.checkEquals("toMinutes 09:30", 570, Utils.toMinutes("09:30"));
        MiniTest.checkEquals("toMinutes 00:00", 0, Utils.toMinutes("00:00"));
        MiniTest.check("esHoraValida acepta 18:45", Utils.esHoraValida("18:45"));
        MiniTest.check("esHoraValida rechaza 25:00", !Utils.esHoraValida("25:00"));
        MiniTest.check("esHoraValida rechaza 9h30", !Utils.esHoraValida("9h30"));
        MiniTest.check("esFechaValida acepta 2026-06-15", Utils.esFechaValida("2026-06-15"));
        MiniTest.check("esFechaValida rechaza 15-06-2026", !Utils.esFechaValida("15-06-2026"));
        MiniTest.checkEquals("json escapa comillas", "dijo \\\"hola\\\"", Utils.json("dijo \"hola\""));
        MiniTest.checkEquals("html escapa etiquetas", "&lt;b&gt;", Utils.html("<b>"));
        MiniTest.checkEquals("limpiarCsv quita puntos y coma", "a,b", Utils.limpiarCsv("a;b"));
    }
}
