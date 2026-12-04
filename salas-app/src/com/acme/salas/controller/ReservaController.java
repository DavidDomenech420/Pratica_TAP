package com.acme.salas.controller;

import com.acme.salas.model.Sala;
import com.acme.salas.service.ReservaService;
import com.acme.salas.service.SalaService;
import com.acme.salas.util.Http;
import com.acme.salas.util.TemplateEngine;
import com.acme.salas.util.Utils;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ReservaController {

    private ReservaService reservaService;
    private SalaService salaService;

    public ReservaController(ReservaService reservaService, SalaService salaService) {
        this.reservaService = reservaService;
        this.salaService = salaService;
    }

    public void handle(HttpExchange ex) throws IOException {
        if (ex.getRequestMethod().equalsIgnoreCase("POST")) {
            Map<String, String> form = Http.parseForm(ex);
            String error = reservaService.crearDesdeWeb(form);
            if (error == null) {
                Http.redirect(ex, "/sala?id=" + form.get("salaId"));
            } else {
                pintarFormulario(ex, form.get("salaId"), error);
            }
        } else {
            Map<String, String> q = Http.parseQuery(ex);
            pintarFormulario(ex, q.get("salaId"), "");
        }
    }

    private void pintarFormulario(HttpExchange ex, String salaIdSeleccionada, String error) throws IOException {
        String opciones = "";
        for (Sala s : salaService.listar()) {
            String sel = "";
            if (salaIdSeleccionada != null && salaIdSeleccionada.equals(String.valueOf(s.id))) {
                sel = " selected";
            }
            opciones = opciones + "<option value='" + s.id + "'" + sel + ">" + Utils.html(s.nombre)
                    + " (cap. " + s.capacidad + ")</option>";
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("opcionesSalas", opciones);
        if (error == null || error.isEmpty()) {
            vars.put("error", "");
        } else {
            vars.put("error", "<div class='error'>" + error + "</div>");
        }
        Http.sendHtml(ex, 200, TemplateEngine.render("reservar.html", vars));
    }
}
