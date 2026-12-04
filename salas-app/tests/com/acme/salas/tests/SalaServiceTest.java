package com.acme.salas.tests;

import com.acme.salas.model.Sala;
import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.repo.CsvSalaRepository;
import com.acme.salas.service.SalaService;

import java.util.List;

public class SalaServiceTest {

    public static void run() throws Exception {
        System.out.println("SalaServiceTest");
        Fixtures.prepararDatos();
        SalaService servicio = new SalaService(new CsvSalaRepository(), new CsvReservaRepository());

        MiniTest.checkEquals("listar devuelve 3 salas", 3, servicio.listar().size());
        MiniTest.checkEquals("buscarPorId(2) es Marte", "Marte", servicio.buscarPorId(2).nombre);
        MiniTest.check("buscarPorId(99) devuelve null", servicio.buscarPorId(99) == null);

        // Jupiter esta ocupada de 10:00 a 11:00 el 2026-06-15
        List<Sala> libres = servicio.buscarDisponibles("2026-06-15", "10:30", "11:30", 0);
        boolean estaJupiter = false;
        for (Sala s : libres) {
            if (s.id == 1) estaJupiter = true;
        }
        MiniTest.check("Júpiter NO aparece libre si la franja se solapa", !estaJupiter);

        List<Sala> libres2 = servicio.buscarDisponibles("2026-06-15", "11:00", "12:00", 0);
        boolean estaJupiter2 = false;
        for (Sala s : libres2) {
            if (s.id == 1) estaJupiter2 = true;
        }
        MiniTest.check("Júpiter SÍ aparece libre justo al terminar su reserva", estaJupiter2);

        List<Sala> grandes = servicio.buscarDisponibles("2026-06-20", "10:00", "11:00", 10);
        MiniTest.checkEquals("filtro de capacidad minima 10 deja solo 1 sala", 1, grandes.size());
    }
}
