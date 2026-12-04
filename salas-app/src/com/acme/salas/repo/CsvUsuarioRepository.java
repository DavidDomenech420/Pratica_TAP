package com.acme.salas.repo;

import com.acme.salas.Config;
import com.acme.salas.model.Usuario;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvUsuarioRepository {

    public List<Usuario> findAll() {
        List<Usuario> usuarios = new ArrayList<>();
        try {
            List<String> lineas = Files.readAllLines(Paths.get(Config.DATA_DIR, "users.csv"), StandardCharsets.UTF_8);
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                if (linea.trim().isEmpty()) continue;
                String[] c = linea.split(";");
                usuarios.add(new Usuario(c[0], c[1], c[2]));
            }
        } catch (IOException e) {
            System.out.println("ERROR leyendo users.csv: " + e.getMessage());
        }
        return usuarios;
    }

    public Usuario buscarPorEmail(String email) {
        for (Usuario u : findAll()) {
            if (u.email.equalsIgnoreCase(email)) return u;
        }
        return null;
    }
}
