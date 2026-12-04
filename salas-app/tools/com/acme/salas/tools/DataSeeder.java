package com.acme.salas.tools;

import com.acme.salas.Config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Random;

/**
 * Genera un juego de datos grande para pruebas de rendimiento.
 * Uso: java -cp out com.acme.salas.tools.DataSeeder [numReservas]
 * ATENCION: sobreescribe data/rooms.csv y data/reservations.csv
 */
public class DataSeeder {

    static String[] NOMBRES = {"Júpiter", "Marte", "Venus", "Saturno", "Mercurio", "Neptuno",
            "Urano", "Plutón", "Titán", "Europa", "Ganímedes", "Calisto", "Io", "Tritón",
            "Fobos", "Deimos", "Caronte", "Rea", "Jápeto", "Dione", "Tetis", "Encélado",
            "Mimas", "Hiperión", "Miranda"};

    static String[] MOTIVOS = {"Reunión de equipo", "Llamada con cliente", "Entrevista",
            "Formación", "Demo", "Planificación", "Retro", "Revisión de diseño", "Comité", "1:1"};

    static String[] EMAILS = {"marta.gomez@acme.es", "luis.fernandez@acme.es", "ana.ruiz@acme.es",
            "pedro.santos@acme.es", "carmen.diaz@acme.es"};

    public static void main(String[] args) throws Exception {
        int numReservas = 2000;
        if (args.length > 0) {
            numReservas = Integer.parseInt(args[0]);
        }
        Random rnd = new Random(42);

        StringBuilder rooms = new StringBuilder("id;nombre;capacidad;planta;equipamiento\n");
        for (int i = 0; i < NOMBRES.length; i++) {
            int capacidad = 2 + rnd.nextInt(19);
            int planta = 1 + rnd.nextInt(4);
            rooms.append(i + 1).append(";").append(NOMBRES[i]).append(";")
                 .append(capacidad).append(";").append(planta).append(";TV, pizarra\n");
        }
        Files.write(Paths.get(Config.DATA_DIR, "rooms.csv"), rooms.toString().getBytes(StandardCharsets.UTF_8));

        LocalDate base = LocalDate.of(2026, 6, 15);
        StringBuilder sb = new StringBuilder("id;salaId;fecha;horaInicio;horaFin;email;motivo\n");
        for (int i = 1; i <= numReservas; i++) {
            int salaId = 1 + rnd.nextInt(NOMBRES.length);
            LocalDate fecha = base.plusDays(rnd.nextInt(90) - 45);
            int inicio = 480 + rnd.nextInt(44) * 15;        // entre 08:00 y 18:45
            int duracion = (1 + rnd.nextInt(4)) * 30;        // 30, 60, 90 o 120 min
            int fin = Math.min(inicio + duracion, 1200);
            String horaInicio = String.format("%02d:%02d", inicio / 60, inicio % 60);
            String horaFin = String.format("%02d:%02d", fin / 60, fin % 60);
            sb.append(i).append(";").append(salaId).append(";").append(fecha).append(";")
              .append(horaInicio).append(";").append(horaFin).append(";")
              .append(EMAILS[rnd.nextInt(EMAILS.length)]).append(";")
              .append(MOTIVOS[rnd.nextInt(MOTIVOS.length)]).append("\n");
        }
        Files.write(Paths.get(Config.DATA_DIR, "reservations.csv"), sb.toString().getBytes(StandardCharsets.UTF_8));

        System.out.println("Generadas " + numReservas + " reservas y " + NOMBRES.length
                + " salas en " + Config.DATA_DIR + "/");
        System.out.println("AVISO: se han sobreescrito rooms.csv y reservations.csv");
    }
}
