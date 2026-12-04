package com.acme.salas.util;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Http {

    public static Map<String, String> parseQuery(HttpExchange ex) {
        return parsePares(ex.getRequestURI().getRawQuery());
    }

    public static Map<String, String> parseForm(HttpExchange ex) throws IOException {
        InputStream is = ex.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        return parsePares(body);
    }

    private static Map<String, String> parsePares(String raw) {
        Map<String, String> mapa = new HashMap<>();
        if (raw == null || raw.isEmpty()) return mapa;
        String[] pares = raw.split("&");
        for (String par : pares) {
            int idx = par.indexOf('=');
            if (idx < 0) continue;
            String clave = URLDecoder.decode(par.substring(0, idx), StandardCharsets.UTF_8);
            String valor = URLDecoder.decode(par.substring(idx + 1), StandardCharsets.UTF_8);
            mapa.put(clave, valor);
        }
        return mapa;
    }

    public static void sendHtml(HttpExchange ex, int codigo, String html) throws IOException {
        byte[] datos = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(codigo, datos.length);
        OutputStream os = ex.getResponseBody();
        os.write(datos);
        os.close();
    }

    public static void sendJson(HttpExchange ex, int codigo, String json) throws IOException {
        byte[] datos = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(codigo, datos.length);
        OutputStream os = ex.getResponseBody();
        os.write(datos);
        os.close();
    }

    public static void redirect(HttpExchange ex, String destino) throws IOException {
        ex.getResponseHeaders().set("Location", destino);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }
}
