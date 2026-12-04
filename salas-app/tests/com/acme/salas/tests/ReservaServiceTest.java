package com.acme.salas.tests;

import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.repo.CsvSalaRepository;
import com.acme.salas.service.ReservaService;

import java.util.HashMap;
import java.util.Map;

public class ReservaServiceTest {

    private static Map<String, String> formBase() {
        Map<String, String> form = new HashMap<>();
        form.put("salaId", "1");
        form.put("fecha", "2026-06-20");
        form.put("horaInicio", "10:00");
        form.put("horaFin", "11:00");
        form.put("email", "test@acme.es");
        form.put("motivo", "Prueba");
        return form;
    }

    public static void run() throws Exception {
        System.out.println("ReservaServiceTest");
        Fixtures.prepararDatos();
        CsvReservaRepository reservaRepo = new CsvReservaRepository();
        ReservaService servicio = new ReservaService(reservaRepo, new CsvSalaRepository());

        int antes = reservaRepo.findAll().size();
        String error = servicio.crearDesdeWeb(formBase());
        MiniTest.check("crear reserva valida no devuelve error", error == null);
        MiniTest.checkEquals("la reserva queda guardada", antes + 1, reservaRepo.findAll().size());

        Map<String, String> repetida = formBase();
        repetida.put("fecha", "2026-06-15");
        repetida.put("horaInicio", "10:00");
        repetida.put("horaFin", "11:00");
        String e2 = servicio.crearDesdeWeb(repetida);
        MiniTest.check("rechaza una reserva en la misma franja exacta", e2 != null);

        Map<String, String> cruzada = formBase();
        cruzada.put("fecha", "2026-06-15");
        cruzada.put("horaInicio", "10:30");
        cruzada.put("horaFin", "11:30");
        String e3 = servicio.crearDesdeWeb(cruzada);
        MiniTest.check("rechaza una reserva que empieza dentro de otra", e3 != null);

        Map<String, String> alReves = formBase();
        alReves.put("horaInicio", "12:00");
        alReves.put("horaFin", "11:00");
        MiniTest.check("rechaza fin antes de inicio", servicio.crearDesdeWeb(alReves) != null);

        Map<String, String> salaMala = formBase();
        salaMala.put("salaId", "99");
        MiniTest.check("rechaza sala inexistente", servicio.crearDesdeWeb(salaMala) != null);

        Map<String, String> fechaMala = formBase();
        fechaMala.put("fecha", "20/06/2026");
        MiniTest.check("rechaza fecha con formato incorrecto", servicio.crearDesdeWeb(fechaMala) != null);

        Map<String, String> fueraHorario = formBase();
        fueraHorario.put("horaInicio", "07:00");
        fueraHorario.put("horaFin", "08:00");
        MiniTest.check("rechaza reserva antes de las 08:00", servicio.crearDesdeWeb(fueraHorario) != null);

        Map<String, String> sinEmail = formBase();
        sinEmail.put("email", "sin-arroba");
        MiniTest.check("rechaza email sin arroba", servicio.crearDesdeWeb(sinEmail) != null);

        // API: misma validacion basica
        Fixtures.prepararDatos();
        CsvReservaRepository repo2 = new CsvReservaRepository();
        ReservaService servicio2 = new ReservaService(repo2, new CsvSalaRepository());
        MiniTest.check("API crea reserva valida", servicio2.crearDesdeApi(formBase()) == null);
        Map<String, String> apiConflicto = formBase();
        apiConflicto.put("fecha", "2026-06-15");
        MiniTest.check("API rechaza franja exacta ocupada", servicio2.crearDesdeApi(apiConflicto) != null);
    }
}
