package com.acme.salas.controller;

import com.acme.salas.model.Reserva;
import com.acme.salas.model.Sala;
import com.acme.salas.service.ReservaService;
import com.acme.salas.service.SalaService;
import com.acme.salas.util.Http;
import com.acme.salas.util.Utils;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ApiController {

    private SalaService salaService;
    private ReservaService reservaService;

    public ApiController(SalaService salaService, ReservaService reservaService) {
        this.salaService = salaService;
        this.reservaService = reservaService;
    }

    public void salas(HttpExchange ex) throws IOException {
        String json = "[";
        List<Sala> salas = salaService.listar();
        for (int i = 0; i < salas.size(); i++) {
            Sala s = salas.get(i);
            json = json + "{\"id\":" + s.id + ",\"nombre\":\"" + Utils.json(s.nombre)
                    + "\",\"capacidad\":" + s.capacidad + ",\"planta\":" + s.planta
                    + ",\"equipamiento\":\"" + Utils.json(s.equipamiento) + "\"}";
            if (i < salas.size() - 1) {
                json = json + ",";
            }
        }
        json = json + "]";
        Http.sendJson(ex, 200, json);
    }

    public void reservas(HttpExchange ex) throws IOException {
        if (ex.getRequestMethod().equalsIgnoreCase("POST")) {
            crearReserva(ex);
            return;
        }
        Map<String, String> q = Http.parseQuery(ex);
        if (q.get("salaId") == null) {
            Http.sendJson(ex, 200, "{\"error\":\"falta el parametro salaId\"}");
            return;
        }
        int salaId = Utils.parseIntSeguro(q.get("salaId"), -1);
        List<Reserva> reservas = reservaService.listarPorSala(salaId);
        String json = "[";
        for (int i = 0; i < reservas.size(); i++) {
            Reserva r = reservas.get(i);
            json = json + "{\"id\":" + r.getId() + ",\"salaId\":" + r.getSalaId()
                    + ",\"fecha\":\"" + r.getFecha() + "\",\"horaInicio\":\"" + r.getHoraInicio()
                    + "\",\"horaFin\":\"" + r.getHoraFin() + "\",\"email\":\"" + Utils.json(r.getEmail())
                    + "\",\"motivo\":\"" + Utils.json(r.getMotivo()) + "\"}";
            if (i < reservas.size() - 1) {
                json = json + ",";
            }
        }
        json = json + "]";
        Http.sendJson(ex, 200, json);
    }

    private void crearReserva(HttpExchange ex) throws IOException {
        Map<String, String> params = Http.parseForm(ex);
        String error = reservaService.crearDesdeApi(params);
        if (error != null) {
            Http.sendJson(ex, 200, "{\"ok\":false,\"error\":\"" + Utils.json(error) + "\"}");
        } else {
            Http.sendJson(ex, 200, "{\"ok\":true}");
        }
    }

    public void disponibilidad(HttpExchange ex) throws IOException {
        Map<String, String> q = Http.parseQuery(ex);
        String fecha = q.get("fecha");
        String desde = q.get("desde");
        String hasta = q.get("hasta");
        if (!Utils.esFechaValida(fecha) || !Utils.esHoraValida(desde) || !Utils.esHoraValida(hasta)) {
            Http.sendJson(ex, 400, "{\"error\":\"parametros invalidos, se espera fecha, desde y hasta\"}");
            return;
        }
        int capacidad = Utils.parseIntSeguro(q.get("capacidad"), 0);
        List<Sala> libres = salaService.buscarDisponibles(fecha, desde, hasta, capacidad);
        String json = "[";
        for (int i = 0; i < libres.size(); i++) {
            Sala s = libres.get(i);
            json = json + "{\"id\":" + s.id + ",\"nombre\":\"" + Utils.json(s.nombre)
                    + "\",\"capacidad\":" + s.capacidad + "}";
            if (i < libres.size() - 1) {
                json = json + ",";
            }
        }
        json = json + "]";
        Http.sendJson(ex, 200, json);
    }
}
