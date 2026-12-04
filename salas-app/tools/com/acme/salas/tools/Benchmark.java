package com.acme.salas.tools;

import com.acme.salas.model.Sala;
import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.repo.CsvSalaRepository;
import com.acme.salas.service.SalaService;

import java.util.List;

/**
 * Mide el tiempo de la busqueda de disponibilidad con los datos actuales de data/.
 * Uso: java -cp out com.acme.salas.tools.Benchmark
 * Este es el arnes oficial de medida del ticket de rendimiento (SALAS-104).
 */
public class Benchmark {

    public static void main(String[] args) {
        SalaService servicio = new SalaService(new CsvSalaRepository(), new CsvReservaRepository());

        // calentamiento
        servicio.buscarDisponibles("2026-06-15", "09:00", "10:00", 4);

        int repeticiones = 5;
        long total = 0;
        long peor = 0;
        List<Sala> resultado = null;
        for (int i = 1; i <= repeticiones; i++) {
            long t0 = System.nanoTime();
            resultado = servicio.buscarDisponibles("2026-06-15", "09:00", "10:00", 4);
            long ms = (System.nanoTime() - t0) / 1_000_000;
            total += ms;
            if (ms > peor) peor = ms;
            System.out.println("Ejecución " + i + ": " + ms + " ms (" + resultado.size() + " salas libres)");
        }
        System.out.println();
        System.out.println("Media: " + (total / repeticiones) + " ms | Peor caso: " + peor + " ms");
    }
}
