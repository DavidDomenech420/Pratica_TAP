package com.acme.salas.controller;

import com.acme.salas.model.Sala;
import com.acme.salas.service.SalaService;
import com.acme.salas.util.Http;
import com.acme.salas.util.TemplateEngine;
import com.acme.salas.util.Utils;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DisponibilidadController {

    private SalaService salaService;

    public DisponibilidadController(SalaService salaService) {
        this.salaService = salaService;
    }

    public void handle(HttpExchange ex) throws IOException {
        Map<String, String> q = Http.parseQuery(ex);
        String fecha = q.get("fecha");
        String desde = q.get("desde");
        String hasta = q.get("hasta");
        String capacidadStr = q.get("capacidad");

        Map<String, String> vars = new HashMap<>();
        vars.put("fecha", fecha == null ? "" : fecha);
        vars.put("desde", desde == null ? "" : desde);
        vars.put("hasta", hasta == null ? "" : hasta);
        vars.put("capacidad", capacidadStr == null ? "" : capacidadStr);

        if (fecha == null || desde == null || hasta == null) {
            vars.put("resultado", "");
            Http.sendHtml(ex, 200, TemplateEngine.render("disponibilidad.html", vars));
            return;
        }

        if (!Utils.esFechaValida(fecha) || !Utils.esHoraValida(desde) || !Utils.esHoraValida(hasta)) {
            vars.put("resultado", "<div class='error'><b>Error:</b> revisa la fecha y las horas.</div>");
            Http.sendHtml(ex, 200, TemplateEngine.render("disponibilidad.html", vars));
            return;
        }

        int capacidad = Utils.parseIntSeguro(capacidadStr, 0);
        long t0 = System.currentTimeMillis();
        List<Sala> libres = salaService.buscarDisponibles(fecha, desde, hasta, capacidad);
        long ms = System.currentTimeMillis() - t0;

        String filas = "";
        for (Sala s : libres) {
            filas = filas + "<tr><td><a href='/sala?id=" + s.id + "'>" + Utils.html(s.nombre)
                    + "</a></td><td>" + s.capacidad + "</td><td>" + s.planta + "</td>"
                    + "<td><a href='/reservar?salaId=" + s.id + "'>Reservar</a></td></tr>";
        }
        if (filas.isEmpty()) {
            filas = "<tr><td colspan='4'>No hay salas libres con esos criterios</td></tr>";
        }
        String tabla = "<h2>Salas libres el " + Utils.html(fecha) + " de " + Utils.html(desde)
                + " a " + Utils.html(hasta) + "</h2>"
                + "<table><tr><th>Sala</th><th>Capacidad</th><th>Planta</th><th></th></tr>"
                + filas + "</table>"
                + "<p class='nota'>Consulta completada en " + ms + " ms</p>";
        vars.put("resultado", tabla);
        Http.sendHtml(ex, 200, TemplateEngine.render("disponibilidad.html", vars));
    }
}
