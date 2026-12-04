package com.acme.salas.service;

import com.acme.salas.model.Reserva;
import com.acme.salas.model.Sala;
import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.repo.CsvSalaRepository;
import com.acme.salas.util.Utils;

import java.util.List;
import java.util.Map;

public class ReservaService {

    private CsvReservaRepository reservaRepo;
    private CsvSalaRepository salaRepo;

    public ReservaService(CsvReservaRepository reservaRepo, CsvSalaRepository salaRepo) {
        this.reservaRepo = reservaRepo;
        this.salaRepo = salaRepo;
    }

    public List<Reserva> listarPorSala(int salaId) {
        return reservaRepo.buscarPorSala(salaId);
    }

    // Crea una reserva desde el formulario web. Devuelve null si todo va bien
    // o un mensaje de error listo para pintar en la pagina si algo falla.
    public String crearDesdeWeb(Map<String, String> form) {
        String salaIdStr = form.get("salaId");
        String fecha = form.get("fecha");
        String horaInicio = form.get("horaInicio");
        String horaFin = form.get("horaFin");
        String email = form.get("email");
        String motivo = form.get("motivo");

        if (salaIdStr == null || salaIdStr.trim().isEmpty()) {
            return "<b>Error:</b> falta la sala.";
        }
        int salaId = Utils.parseIntSeguro(salaIdStr, -1);
        Sala sala = salaRepo.buscarPorId(salaId);
        if (sala == null) {
            return "<b>Error:</b> la sala indicada no existe.";
        }
        if (!Utils.esFechaValida(fecha)) {
            return "<b>Error:</b> la fecha no es v&aacute;lida (formato yyyy-MM-dd).";
        }
        if (!Utils.esHoraValida(horaInicio) || !Utils.esHoraValida(horaFin)) {
            return "<b>Error:</b> las horas no son v&aacute;lidas (formato HH:mm).";
        }
        int ini = Utils.toMinutes(horaInicio);
        int fin = Utils.toMinutes(horaFin);
        if (fin <= ini) {
            return "<b>Error:</b> la hora de fin debe ser posterior a la de inicio.";
        }
        if (ini < 480 || fin > 1200) {
            return "<b>Error:</b> el horario de reservas es de 08:00 a 20:00.";
        }
        if (email == null || !email.contains("@")) {
            return "<b>Error:</b> el email no es v&aacute;lido.";
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            return "<b>Error:</b> indica un motivo para la reserva.";
        }
        for (Reserva existente : reservaRepo.buscarPorSala(salaId)) {
            if (existente.getFecha().equals(fecha)) {
                if (hayConflicto(existente, ini, fin)) {
                    return "<b>Error:</b> la sala ya est&aacute; reservada de "
                            + existente.getHoraInicio() + " a " + existente.getHoraFin() + ".";
                }
            }
        }

        Reserva r = new Reserva(reservaRepo.siguienteId(), salaId, fecha, horaInicio, horaFin,
                email.trim(), motivo.trim());
        reservaRepo.guardar(r);
        return null;
    }

    // Crea una reserva desde la API. Devuelve null si todo va bien
    // o el mensaje de error para el JSON de respuesta.
    public String crearDesdeApi(Map<String, String> params) {
        String salaIdStr = params.get("salaId");
        String fecha = params.get("fecha");
        String horaInicio = params.get("horaInicio");
        String horaFin = params.get("horaFin");
        String email = params.get("email");
        String motivo = params.get("motivo");

        if (salaIdStr == null || salaIdStr.trim().isEmpty()) {
            return "falta el parametro salaId";
        }
        int salaId = Utils.parseIntSeguro(salaIdStr, -1);
        Sala sala = salaRepo.buscarPorId(salaId);
        if (sala == null) {
            return "la sala no existe";
        }
        if (!Utils.esFechaValida(fecha)) {
            return "fecha invalida, formato esperado yyyy-MM-dd";
        }
        if (!Utils.esHoraValida(horaInicio) || !Utils.esHoraValida(horaFin)) {
            return "hora invalida, formato esperado HH:mm";
        }
        int ini = Utils.toMinutes(horaInicio);
        int fin = Utils.toMinutes(horaFin);
        if (fin <= ini) {
            return "la hora de fin debe ser posterior a la de inicio";
        }
        if (ini < 480 || fin > 1200) {
            return "fuera del horario permitido (08:00 a 20:00)";
        }
        if (email == null || !email.contains("@")) {
            return "email invalido";
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            return "falta el motivo";
        }
        for (Reserva existente : reservaRepo.buscarPorSala(salaId)) {
            if (existente.getFecha().equals(fecha)) {
                if (hayConflicto(existente, ini, fin)) {
                    return "conflicto con una reserva existente de " + existente.getHoraInicio()
                            + " a " + existente.getHoraFin();
                }
            }
        }

        Reserva r = new Reserva(reservaRepo.siguienteId(), salaId, fecha, horaInicio, horaFin,
                email.trim(), motivo.trim());
        reservaRepo.guardar(r);
        return null;
    }

    // un solape ocurre si la nueva reserva empieza o termina dentro de otra existente
    private boolean hayConflicto(Reserva existente, int ini, int fin) {
        int exIni = Utils.toMinutes(existente.getHoraInicio());
        int exFin = Utils.toMinutes(existente.getHoraFin());
        if (ini >= exIni && ini < exFin) {
            return true;
        }
        if (fin > exIni && fin <= exFin) {
            return true;
        }
        return false;
    }
}
