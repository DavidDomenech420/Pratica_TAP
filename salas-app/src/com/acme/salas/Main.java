package com.acme.salas;

import com.acme.salas.controller.ApiController;
import com.acme.salas.controller.DisponibilidadController;
import com.acme.salas.controller.HomeController;
import com.acme.salas.controller.ReservaController;
import com.acme.salas.controller.SalasController;
import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.repo.CsvSalaRepository;
import com.acme.salas.repo.CsvUsuarioRepository;
import com.acme.salas.service.ReservaService;
import com.acme.salas.service.SalaService;
import com.acme.salas.service.UsuarioService;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws Exception {
        CsvSalaRepository salaRepo = new CsvSalaRepository();
        CsvReservaRepository reservaRepo = new CsvReservaRepository();
        CsvUsuarioRepository usuarioRepo = new CsvUsuarioRepository();

        SalaService salaService = new SalaService(salaRepo, reservaRepo);
        ReservaService reservaService = new ReservaService(reservaRepo, salaRepo);
        UsuarioService usuarioService = new UsuarioService(usuarioRepo);

        HomeController home = new HomeController(salaService, reservaRepo);
        SalasController salas = new SalasController(salaService);
        ReservaController reservas = new ReservaController(reservaService, salaService);
        DisponibilidadController disponibilidad = new DisponibilidadController(salaService);
        ApiController api = new ApiController(salaService, reservaService);

        HttpServer server = HttpServer.create(new InetSocketAddress(Config.PORT), 0);
        server.createContext("/", home::handle);
        server.createContext("/salas", salas::listado);
        server.createContext("/sala", ex -> salas.detalle(ex, reservaService));
        server.createContext("/reservar", reservas::handle);
        server.createContext("/disponibilidad", disponibilidad::handle);
        server.createContext("/api/salas", api::salas);
        server.createContext("/api/reservas", api::reservas);
        server.createContext("/api/disponibilidad", api::disponibilidad);
        server.setExecutor(null);
        server.start();

        System.out.println("SalaFlex arrancado en http://localhost:" + Config.PORT);
        System.out.println("Usuarios cargados: " + usuarioService.listar().size());
    }
}
