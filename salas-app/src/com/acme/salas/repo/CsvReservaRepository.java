package com.acme.salas.repo;

import com.acme.salas.Config;
import com.acme.salas.model.Reserva;
import com.acme.salas.util.Utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvReservaRepository {

    public List<Reserva> findAll() {
        List<Reserva> reservas = new ArrayList<>();
        try {
            List<String> lineas = Files.readAllLines(Paths.get(Config.DATA_DIR, "reservations.csv"), StandardCharsets.UTF_8);
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                if (linea.trim().isEmpty()) continue;
                String[] c = linea.split(";", -1);
                Reserva r = new Reserva(Integer.parseInt(c[0]), Integer.parseInt(c[1]), c[2], c[3], c[4], c[5], c[6]);
                reservas.add(r);
            }
        } catch (IOException e) {
            System.out.println("ERROR leyendo reservations.csv: " + e.getMessage());
        }
        ordenarPorFecha(reservas);
        return reservas;
    }

    // ordena por fecha y hora de inicio para que las vistas salgan ordenadas
    private void ordenarPorFecha(List<Reserva> lista) {
        for (int i = 0; i < lista.size(); i++) {
            for (int j = 0; j < lista.size() - 1; j++) {
                Reserva a = lista.get(j);
                Reserva b = lista.get(j + 1);
                String claveA = a.getFecha() + " " + a.getHoraInicio();
                String claveB = b.getFecha() + " " + b.getHoraInicio();
                if (claveA.compareTo(claveB) > 0) {
                    lista.set(j, b);
                    lista.set(j + 1, a);
                }
            }
        }
    }

    public List<Reserva> buscarPorSala(int salaId) {
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : findAll()) {
            if (r.getSalaId() == salaId) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public int siguienteId() {
        int max = 0;
        for (Reserva r : findAll()) {
            if (r.getId() > max) max = r.getId();
        }
        return max + 1;
    }

    public void guardar(Reserva nueva) {
        List<Reserva> todas = findAll();
        todas.add(nueva);
        reescribir(todas);
    }

    private void reescribir(List<Reserva> reservas) {
        StringBuilder sb = new StringBuilder();
        sb.append("id;salaId;fecha;horaInicio;horaFin;email;motivo\n");
        for (Reserva r : reservas) {
            sb.append(r.getId()).append(";")
              .append(r.getSalaId()).append(";")
              .append(r.getFecha()).append(";")
              .append(r.getHoraInicio()).append(";")
              .append(r.getHoraFin()).append(";")
              .append(Utils.limpiarCsv(r.getEmail())).append(";")
              .append(Utils.limpiarCsv(r.getMotivo())).append("\n");
        }
        try {
            Files.write(Paths.get(Config.DATA_DIR, "reservations.csv"), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.out.println("ERROR escribiendo reservations.csv: " + e.getMessage());
        }
    }
}
