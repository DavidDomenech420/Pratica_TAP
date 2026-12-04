package com.acme.salas.service;

import com.acme.salas.model.Reserva;
import com.acme.salas.model.Sala;
import com.acme.salas.repo.CsvReservaRepository;
import com.acme.salas.repo.CsvSalaRepository;
import com.acme.salas.util.Utils;

import java.util.ArrayList;
import java.util.List;

public class SalaService {

    private CsvSalaRepository salaRepo;
    private CsvReservaRepository reservaRepo;

    public SalaService(CsvSalaRepository salaRepo, CsvReservaRepository reservaRepo) {
        this.salaRepo = salaRepo;
        this.reservaRepo = reservaRepo;
    }

    public List<Sala> listar() {
        return salaRepo.findAll();
    }

    public Sala buscarPorId(int id) {
        return salaRepo.buscarPorId(id);
    }

    // Devuelve las salas libres en la fecha y franja indicadas con capacidad minima.
    public List<Sala> buscarDisponibles(String fecha, String desde, String hasta, int capacidadMin) {
        List<Sala> disponibles = new ArrayList<>();
        int ini = Utils.toMinutes(desde);
        int fin = Utils.toMinutes(hasta);
        for (Sala sala : salaRepo.findAll()) {
            if (sala.capacidad < capacidadMin) {
                continue;
            }
            boolean libre = true;
            for (Reserva r : reservaRepo.buscarPorSala(sala.id)) {
                if (!r.getFecha().equals(fecha)) {
                    continue;
                }
                int rIni = Utils.toMinutes(r.getHoraInicio());
                int rFin = Utils.toMinutes(r.getHoraFin());
                if (ini < rFin && fin > rIni) {
                    libre = false;
                    break;
                }
            }
            if (libre) {
                disponibles.add(sala);
            }
        }
        return disponibles;
    }
}
