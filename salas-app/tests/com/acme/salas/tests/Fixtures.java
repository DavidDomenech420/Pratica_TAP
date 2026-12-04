package com.acme.salas.tests;

import com.acme.salas.Config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Fixtures {

    // Crea un directorio temporal con datos pequenos y apunta Config.DATA_DIR a el.
    public static void prepararDatos() throws IOException {
        Path dir = Files.createTempDirectory("salaflex-test");

        String rooms = "id;nombre;capacidad;planta;equipamiento\n"
                + "1;Júpiter;12;2;TV\n"
                + "2;Marte;6;2;Pizarra\n"
                + "3;Venus;4;1;TV\n";
        Files.write(dir.resolve("rooms.csv"), rooms.getBytes(StandardCharsets.UTF_8));

        String users = "email;nombre;departamento\n"
                + "test@acme.es;Tester;QA\n";
        Files.write(dir.resolve("users.csv"), users.getBytes(StandardCharsets.UTF_8));

        String reservas = "id;salaId;fecha;horaInicio;horaFin;email;motivo\n"
                + "1;1;2026-06-15;10:00;11:00;test@acme.es;Reunión existente\n"
                + "2;2;2026-06-15;09:00;10:00;test@acme.es;Otra reunión\n";
        Files.write(dir.resolve("reservations.csv"), reservas.getBytes(StandardCharsets.UTF_8));

        Config.DATA_DIR = dir.toString();
    }
}
