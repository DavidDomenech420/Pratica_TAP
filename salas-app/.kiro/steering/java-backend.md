---
trigger: src/**
---

# Convenciones de Backend Java (`src/com/acme/salas/`)

## Responsabilidades por paquete
- `com.acme.salas.controller`: Extrae parámetros HTTP (`Http.parseQuery`, `Http.parseForm`), delega la lógica en los servicios y construye respuestas (`Http.sendHtml`, `Http.sendJson`, `Http.redirect` con código `303`).
- `com.acme.salas.service`: Contiene todas las reglas de negocio, validaciones de dominio y coordinación entre repositorios. Nunca devuelve fragmentos HTML ni códigos HTTP.
- `com.acme.salas.repo`: Lectura y escritura de los ficheros CSV en `Config.DATA_DIR`. Sanea textos antes de escribir con `Utils.limpiarCsv(...)`.
- `com.acme.salas.model`: Clases de datos puras sin lógica de negocio ni dependencias de E/S.
- `com.acme.salas.util`: Utilidades transversales (`Http`, `TemplateEngine`, `Utils`).

## Convenciones reales del código (a mantener)
- **Acceso a campos de `model`:**
  - `Reserva` usa atributos `private` con getters/setters (`getId()`, `getSalaId()`, `getFecha()`, `getHoraInicio()`, `getHoraFin()`, `getEmail()`, `getMotivo()`).
  - `Sala` (`id`, `nombre`, `capacidad`, `planta`, `equipamiento`) y `Usuario` (`email`, `nombre`, `departamento`) usan atributos `public` directos sin getters/setters.
- **Formatos y validaciones:**
  - Fechas en `yyyy-MM-dd` (`Utils.esFechaValida`, `Utils.hoy()`).
  - Horas en `HH:mm` (`Utils.esHoraValida`, `Utils.toMinutes()`).
  - Escapado obligatorio: `Utils.html(...)` antes de insertar datos en HTML y `Utils.json(...)` al construir respuestas JSON manualmente.
- **Contratos de `ApiController` (`/api/*`):**
  - Las peticiones `POST` reciben parámetros `application/x-www-form-urlencoded` leídos con `Http.parseForm(ex)`, nunca JSON en el cuerpo.
  - Los endpoints de mutación (`/api/reservas`) devuelven HTTP `200` con `{"ok":true}` en éxito o `{"ok":false,"error":"..."}` en error de validación/negocio.
  - Los endpoints de consulta (`/api/disponibilidad`) devuelven HTTP `400` con `{"error":"..."}` ante parámetros mal formados y HTTP `200` con array JSON si son válidos.

## Defectos heredados (NO replicar como convención)
- **HTML en `ReservaService`:** `crearDesdeWeb` devuelve mensajes con etiquetas `<b>Error:</b>` y entidades HTML. El código nuevo debe devolver errores en texto plano desde `service` y formatear el HTML en `controller`.
- **Números mágicos:** Horarios como `480` (08:00) y `1200` (20:00) están hardcodeados en `ReservaService`. Extraerlos como constantes con nombre descriptivo (`HORA_APERTURA_MIN`, `HORA_CIERRE_MIN`) cuando se toque esa clase.
- **Ordenación burbuja $O(N^2)$ en `CsvReservaRepository`:** No escribir bucles anidados manuales para ordenar; usar `List.sort` / `Comparator`.
- **Rutas registradas:** Toda nueva ruta HTTP debe registrarse explícitamente en `Main.main` con `server.createContext(...)`.