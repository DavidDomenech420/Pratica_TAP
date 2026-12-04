package com.acme.salas.controller;

import com.acme.salas.model.Reserva;
import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.service.SalaService;
import com.acme.salas.util.Http;
import com.acme.salas.util.TemplateEngine;
import com.acme.salas.util.Utils;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HomeController {

    private SalaService salaService;
    private CsvReservaRepository reservaRepo;

    public HomeController(SalaService salaService, CsvReservaRepository reservaRepo) {
        this.salaService = salaService;
        this.reservaRepo = reservaRepo;
    }

    public void handle(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) {
            Http.sendHtml(ex, 404, "<html><body><h1>404 - No encontrado</h1><a href='/'>Volver</a></body></html>");
            return;
        }
        String hoy = Utils.hoy();
        int reservasHoy = 0;
        for (Reserva r : reservaRepo.findAll()) {
            if (r.getFecha().equals(hoy)) {
                reservasHoy++;
            }
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("numSalas", String.valueOf(salaService.listar().size()));
        vars.put("reservasHoy", String.valueOf(reservasHoy));
        vars.put("fecha", hoy);
        Http.sendHtml(ex, 200, TemplateEngine.render("home.html", vars));
    }
}
