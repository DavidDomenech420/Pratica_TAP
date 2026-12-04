package com.acme.salas.repo;

import com.acme.salas.Config;
import com.acme.salas.model.Sala;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvSalaRepository {

    public List<Sala> findAll() {
        List<Sala> salas = new ArrayList<>();
        try {
            List<String> lineas = Files.readAllLines(Paths.get(Config.DATA_DIR, "rooms.csv"), StandardCharsets.UTF_8);
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                if (linea.trim().isEmpty()) continue;
                String[] c = linea.split(";");
                Sala s = new Sala(Integer.parseInt(c[0]), c[1], Integer.parseInt(c[2]), Integer.parseInt(c[3]), c[4]);
                salas.add(s);
            }
        } catch (IOException e) {
            System.out.println("ERROR leyendo rooms.csv: " + e.getMessage());
        }
        return salas;
    }

    public Sala buscarPorId(int id) {
        for (Sala s : findAll()) {
            if (s.id == id) return s;
        }
        return null;
    }
}
