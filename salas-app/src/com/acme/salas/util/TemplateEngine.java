package com.acme.salas.util;

import com.acme.salas.Config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

public class TemplateEngine {

    public static String render(String nombre, Map<String, String> variables) {
        try {
            String contenido = new String(
                    Files.readAllBytes(Paths.get(Config.TEMPLATE_DIR, nombre)),
                    StandardCharsets.UTF_8);
            for (Map.Entry<String, String> e : variables.entrySet()) {
                contenido = contenido.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
            }
            return contenido;
        } catch (IOException e) {
            return "<html><body><h1>Error de plantilla: " + nombre + "</h1></body></html>";
        }
    }
}
