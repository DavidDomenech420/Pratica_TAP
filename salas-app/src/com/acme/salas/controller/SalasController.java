package com.acme.salas.controller;

import com.acme.salas.model.Sala;
import com.acme.salas.service.SalaService;
import com.acme.salas.util.Http;
import com.acme.salas.util.TemplateEngine;
import com.acme.salas.util.Utils;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SalasController {

    private SalaService salaService;

    public SalasController(SalaService salaService) {
        this.salaService = salaService;
    }

    public void listado(HttpExchange ex) throws IOException {
        String filas = "";
        for (Sala s : salaService.listar()) {
            filas = filas + "<tr><td>" + s.id + "</td><td><a href='/sala?id=" + s.id + "'>"
                    + Utils.html(s.nombre) + "</a></td><td>" + s.capacidad + "</td><td>"
                    + s.planta + "</td><td>" + Utils.html(s.equipamiento) + "</td></tr>";
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("filas", filas);
        Http.sendHtml(ex, 200, TemplateEngine.render("salas.html", vars));
    }

    public void detalle(HttpExchange ex, com.acme.salas.service.ReservaService reservaService) throws IOException {
        Map<String, String> q = Http.parseQuery(ex);
        int id = Utils.parseIntSeguro(q.get("id"), -1);
        Sala sala = salaService.buscarPorId(id);
        if (sala == null) {
            Http.sendHtml(ex, 404, "<html><body><h1>Sala no encontrada</h1><a href='/salas'>Volver</a></body></html>");
            return;
        }
        String filas = "";
        for (com.acme.salas.model.Reserva r : reservaService.listarPorSala(id)) {
            filas = filas + "<tr><td>" + r.getFecha() + "</td><td>" + r.getHoraInicio() + " - "
                    + r.getHoraFin() + "</td><td>" + Utils.html(r.getEmail()) + "</td><td>"
                    + Utils.html(r.getMotivo()) + "</td></tr>";
        }
        if (filas.isEmpty()) {
            filas = "<tr><td colspan='4'>Sin reservas</td></tr>";
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("id", String.valueOf(sala.id));
        vars.put("nombre", Utils.html(sala.nombre));
        vars.put("capacidad", String.valueOf(sala.capacidad));
        vars.put("planta", String.valueOf(sala.planta));
        vars.put("equipamiento", Utils.html(sala.equipamiento));
        vars.put("filas", filas);
        Http.sendHtml(ex, 200, TemplateEngine.render("sala.html", vars));
    }
}
