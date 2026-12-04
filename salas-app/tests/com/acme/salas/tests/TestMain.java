package com.acme.salas.tests;

public class TestMain {

    public static void main(String[] args) throws Exception {
        UtilsTest.run();
        SalaServiceTest.run();
        ReservaServiceTest.run();
        System.exit(MiniTest.resumen());
    }
}
